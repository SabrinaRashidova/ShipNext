--  execute wallet withdrawals and bank-card primary changes in one database transaction.
-- These functions use the existing columns read/written by WalletRepositoryImpl.

create or replace function public.add_bank_card_atomic(
    p_card_id uuid,
    p_masked_pan text,
    p_cardholder_name text,
    p_expiry_date text,
    p_card_type text
)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_is_primary boolean;
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;
    perform id from public.wallets where user_id = v_user_id for update;
    if not found then
        raise exception 'Wallet not found';
    end if;
    select not exists(select 1 from public.bank_cards where user_id = v_user_id)
    into v_is_primary;
    insert into public.bank_cards(id, user_id, masked_pan, cardholder_name, expiry_date, card_type, is_primary)
    values (p_card_id, v_user_id, p_masked_pan, p_cardholder_name, p_expiry_date, p_card_type, v_is_primary);
end;
$$;

create or replace function public.wallet_withdraw_atomic(
    p_amount numeric,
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
    v_balance numeric;
    v_card_label text;
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;
    if p_amount is null or p_amount <= 0 then
        raise exception 'Withdrawal amount must be positive';
    end if;

    select id, balance into v_wallet_id, v_balance
    from public.wallets
    where user_id = v_user_id
    for update;

    if v_wallet_id is null then
        raise exception 'Wallet not found';
    end if;
    select masked_pan into v_card_label from public.bank_cards
    where id = p_card_id and user_id = v_user_id
    for update;
    if not found then
        raise exception 'Card not found for this account';
    end if;
    if v_balance < p_amount then
        raise exception 'Insufficient funds';
    end if;

    update public.wallets set balance = v_balance - p_amount where id = v_wallet_id;
    insert into public.wallet_transactions(wallet_id, user_id, title, amount, type, status)
    values (v_wallet_id, v_user_id,
            'Pul yechib olish (' || coalesce(v_card_label, '****') || ')',
            -p_amount, 'FEE', 'PENDING');
end;
$$;

create or replace function public.set_primary_bank_card_atomic(p_card_id uuid)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;

    -- Serialize this account's card mutations against other wallet/card operations.
    perform id from public.wallets where user_id = v_user_id for update;
    if not found then
        raise exception 'Wallet not found';
    end if;

    perform 1 from public.bank_cards
    where id = p_card_id and user_id = v_user_id
    for update;
    if not found then
        raise exception 'Card not found for this account';
    end if;

    update public.bank_cards set is_primary = false where user_id = v_user_id;
    update public.bank_cards set is_primary = true
    where id = p_card_id and user_id = v_user_id;
end;
$$;

create or replace function public.delete_bank_card_atomic(p_card_id uuid)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
    v_user_id uuid := auth.uid();
    v_was_primary boolean;
    v_next_card_id uuid;
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;

    -- Match the locking order used by the primary-card RPC to avoid races.
    perform id from public.wallets where user_id = v_user_id for update;
    if not found then
        raise exception 'Wallet not found';
    end if;

    select is_primary into v_was_primary from public.bank_cards
    where id = p_card_id and user_id = v_user_id for update;
    if not found then
        raise exception 'Card not found for this account';
    end if;

    delete from public.bank_cards where id = p_card_id and user_id = v_user_id;
    if v_was_primary then
        select id into v_next_card_id from public.bank_cards
        where user_id = v_user_id order by id limit 1 for update;
        if v_next_card_id is not null then
            update public.bank_cards set is_primary = true
            where id = v_next_card_id and user_id = v_user_id;
        end if;
    end if;
end;
$$;

--  clients can read their data but cannot directly change wallet balances or card state.
revoke update on public.wallets from authenticated, anon;
revoke insert on public.wallet_transactions from authenticated, anon;
revoke insert, update, delete on public.bank_cards from authenticated, anon;

revoke all on function public.add_bank_card_atomic(uuid, text, text, text, text) from public, anon;
revoke all on function public.wallet_withdraw_atomic(numeric, uuid) from public, anon;
revoke all on function public.set_primary_bank_card_atomic(uuid) from public, anon;
revoke all on function public.delete_bank_card_atomic(uuid) from public, anon;
grant execute on function public.add_bank_card_atomic(uuid, text, text, text, text) to authenticated;
grant execute on function public.wallet_withdraw_atomic(numeric, uuid) to authenticated;
grant execute on function public.set_primary_bank_card_atomic(uuid) to authenticated;
grant execute on function public.delete_bank_card_atomic(uuid) to authenticated;
