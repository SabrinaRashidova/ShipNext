-- Whole UZS amounts are stored as bigint after verifying there are no fractions.

drop function if exists public.create_demo_topup(numeric, text);
drop function if exists public.wallet_withdraw_atomic(numeric, uuid);
drop function if exists public.get_weekly_wallet_credits();

alter table public.wallets
    alter column balance drop default,
    alter column balance type bigint using balance::bigint,
    alter column balance set default 0;

alter table public.wallet_transactions
    alter column amount type bigint using amount::bigint;

alter table public.demo_topup_payments
    alter column amount type bigint using amount::bigint;


create function public.create_demo_topup(
    p_amount bigint,
    p_provider text
)
returns table (
    payment_id uuid,
    demo_reference text,
    amount bigint,
    provider text
)
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_wallet_id uuid;
    v_payment_id uuid := gen_random_uuid();
    v_transaction_id uuid;
    v_reference text :=
        'DEMO-' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 12));
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;

    if p_amount is null or p_amount < 5000 or p_amount > 50000000 then
        raise exception 'Demo top-up amount must be from 5000 to 50000000 UZS';
    end if;

    if p_provider not in ('CLICK', 'PAYME', 'UZUM') then
        raise exception 'Unsupported demo payment provider';
    end if;

    select id
    into v_wallet_id
    from public.wallets
    where user_id = v_user_id
    for update;

    if v_wallet_id is null then
        raise exception 'Wallet not found';
    end if;

    insert into public.wallet_transactions (
        wallet_id, user_id, title, amount, type, status
    )
    values (
        v_wallet_id, v_user_id, 'Demo top-up: ' || v_reference,
        p_amount, 'INCOME', 'PENDING'
    )
    returning id into v_transaction_id;

    insert into public.demo_topup_payments (
        id, user_id, wallet_id, transaction_id, provider,
        amount, demo_reference, status
    )
    values (
        v_payment_id, v_user_id, v_wallet_id, v_transaction_id,
        p_provider, p_amount, v_reference, 'PENDING'
    );

    return query
    select v_payment_id, v_reference, p_amount, p_provider;
end;
$$;


create function public.wallet_withdraw_atomic(
    p_amount bigint,
    p_card_id uuid
)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_wallet_id uuid;
    v_balance bigint;
    v_card_label text;
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;

    if p_amount is null or p_amount <= 0 then
        raise exception 'Withdrawal amount must be positive';
    end if;

    select id, balance
    into v_wallet_id, v_balance
    from public.wallets
    where user_id = v_user_id
    for update;

    if v_wallet_id is null then
        raise exception 'Wallet not found';
    end if;

    select masked_pan
    into v_card_label
    from public.bank_cards
    where id = p_card_id and user_id = v_user_id
    for update;

    if not found then
        raise exception 'Card not found for this account';
    end if;

    if v_balance < p_amount then
        raise exception 'Insufficient funds';
    end if;

    update public.wallets
    set balance = v_balance - p_amount
    where id = v_wallet_id;

    insert into public.wallet_transactions (
        wallet_id, user_id, title, amount, type, status
    )
    values (
        v_wallet_id,
        v_user_id,
        'Pul yechib olish (' || coalesce(v_card_label, '****') || ')',
        -p_amount,
        'FEE',
        'PENDING'
    );
end;
$$;


create function public.get_weekly_wallet_credits()
returns table (
    day_offset integer,
    weekday_number integer,
    amount bigint,
    is_today boolean
)
language sql
stable
set search_path = public
as $$
    with local_today as (
        select (now() at time zone 'Asia/Tashkent')::date as day
    ),
    days as (
        select
            n as offset,
            local_today.day - (6 - n) as day
        from local_today
        cross join generate_series(0, 6) as series(n)
    )
    select
        days.offset::integer,
        extract(isodow from days.day)::integer,
        coalesce(sum(transactions.amount), 0)::bigint,
        days.day = local_today.day
    from days
    cross join local_today
    left join public.wallet_transactions as transactions
        on transactions.user_id = auth.uid()
        and transactions.type = 'INCOME'
        and transactions.status = 'COMPLETED'
        and (transactions.created_at at time zone 'Asia/Tashkent')::date = days.day
    group by days.offset, days.day, local_today.day
    order by days.offset;
$$;


revoke all on function public.create_demo_topup(bigint, text) from public, anon;
revoke all on function public.wallet_withdraw_atomic(bigint, uuid) from public, anon;
revoke all on function public.get_weekly_wallet_credits() from public, anon;

grant execute on function public.create_demo_topup(bigint, text) to authenticated;
grant execute on function public.wallet_withdraw_atomic(bigint, uuid) to authenticated;
grant execute on function public.get_weekly_wallet_credits() to authenticated;