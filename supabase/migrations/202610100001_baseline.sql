


SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;


CREATE SCHEMA IF NOT EXISTS "public";


ALTER SCHEMA "public" OWNER TO "pg_database_owner";


COMMENT ON SCHEMA "public" IS 'standard public schema';



CREATE TYPE "public"."issue_status" AS ENUM (
    'open',
    'in_review',
    'resolved',
    'dismissed'
);


ALTER TYPE "public"."issue_status" OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."add_bank_card_atomic"("p_card_id" "uuid", "p_masked_pan" "text", "p_cardholder_name" "text", "p_expiry_date" "text", "p_card_type" "text") RETURNS "void"
    LANGUAGE "plpgsql" SECURITY DEFINER
    SET "search_path" TO 'public'
    AS $$
declare
    v_user_id uuid := auth.uid();
    v_is_primary boolean;
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;

    -- Lock the user's wallet so simultaneous card additions don't race.
    perform id
    from public.wallets
    where user_id = v_user_id
    for update;

    if not found then
        raise exception 'Wallet not found';
    end if;

    -- Make the first saved card primary.
    select not exists (
        select 1
        from public.bank_cards
        where user_id = v_user_id
    )
    into v_is_primary;

    insert into public.bank_cards (
        id,
        user_id,
        masked_pan,
        cardholder_name,
        expiry_date,
        card_type,
        is_primary
    )
    values (
        p_card_id,
        v_user_id,
        p_masked_pan,
        p_cardholder_name,
        p_expiry_date,
        p_card_type,
        v_is_primary
    );
end;
$$;


ALTER FUNCTION "public"."add_bank_card_atomic"("p_card_id" "uuid", "p_masked_pan" "text", "p_cardholder_name" "text", "p_expiry_date" "text", "p_card_type" "text") OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."calculate_cargo_progress"("p_driver_lat" double precision, "p_driver_lng" double precision, "p_origin_lat" double precision, "p_origin_lng" double precision, "p_dest_lat" double precision, "p_dest_lng" double precision) RETURNS double precision
    LANGUAGE "plpgsql"
    AS $$
DECLARE
    total_dist FLOAT;
    rem_dist FLOAT;
    computed_progress FLOAT;
BEGIN
    IF p_driver_lat IS NULL OR p_driver_lng IS NULL OR 
       p_origin_lat IS NULL OR p_origin_lng IS NULL OR 
       p_dest_lat IS NULL OR p_dest_lng IS NULL THEN
        RETURN 0.0;
    END IF;

    -- Total distance (Haversine in meters)
    total_dist := 6371000 * 2 * asin(sqrt(
        power(sin(radians((p_dest_lat - p_origin_lat) / 2)), 2) +
        cos(radians(p_origin_lat)) * cos(radians(p_dest_lat)) *
        power(sin(radians((p_dest_lng - p_origin_lng) / 2)), 2)
    ));

    -- Remaining distance
    rem_dist := 6371000 * 2 * asin(sqrt(
        power(sin(radians((p_dest_lat - p_driver_lat) / 2)), 2) +
        cos(radians(p_driver_lat)) * cos(radians(p_dest_lat)) *
        power(sin(radians((p_dest_lng - p_driver_lng) / 2)), 2)
    ));

    IF total_dist <= 0 THEN
        RETURN 0.0;
    END IF;

    computed_progress := (total_dist - rem_dist) / total_dist;

    IF computed_progress < 0.0 THEN RETURN 0.0; END IF;
    IF computed_progress > 1.0 THEN RETURN 1.0; END IF;

    RETURN computed_progress;
END;
$$;


ALTER FUNCTION "public"."calculate_cargo_progress"("p_driver_lat" double precision, "p_driver_lng" double precision, "p_origin_lat" double precision, "p_origin_lng" double precision, "p_dest_lat" double precision, "p_dest_lng" double precision) OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."create_demo_topup"("p_amount" numeric, "p_provider" "text") RETURNS TABLE("payment_id" "uuid", "demo_reference" "text", "amount" numeric, "provider" "text")
    LANGUAGE "plpgsql" SECURITY DEFINER
    SET "search_path" TO 'public'
    AS $$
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

   if p_amount is null
     or p_amount < 5000
       or p_amount > 5000000
       or p_amount <> trunc(p_amount) then
        raise exception 'Demo top-up amount must be a whole number from 5000 to 50000000 UZS';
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
        wallet_id,
        user_id,
        title,
        amount,
        type,
        status
    )
    values (
        v_wallet_id,
        v_user_id,
        'Demo top-up: ' || v_reference,
        p_amount,
        'INCOME',
        'PENDING'
    )
    returning id into v_transaction_id;

    insert into public.demo_topup_payments (
        id,
        user_id,
        wallet_id,
        transaction_id,
        provider,
        amount,
        demo_reference,
        status
    )
    values (
        v_payment_id,
        v_user_id,
        v_wallet_id,
        v_transaction_id,
        p_provider,
        p_amount,
        v_reference,
        'PENDING'
    );

    return query
    select v_payment_id, v_reference, p_amount, p_provider;
end;
$$;


ALTER FUNCTION "public"."create_demo_topup"("p_amount" numeric, "p_provider" "text") OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."delete_bank_card_atomic"("p_card_id" "uuid") RETURNS "void"
    LANGUAGE "plpgsql" SECURITY DEFINER
    SET "search_path" TO 'public'
    AS $$ 
declare
    v_user_id uuid := auth.uid();
    v_was_primary boolean;
    v_next_card_id uuid;
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;

    -- Lock this user's wallet to serialize card changes.
    perform id
    from public.wallets
    where user_id = v_user_id
    for update;

    if not found then
        raise exception 'Wallet not found';
    end if;

    -- Ensure the card belongs to the signed-in user.
    select is_primary
    into v_was_primary
    from public.bank_cards
    where id = p_card_id
      and user_id = v_user_id
    for update;

    if not found then
        raise exception 'Card not found for this account';
    end if;

    delete from public.bank_cards
    where id = p_card_id
      and user_id = v_user_id;

    -- If the deleted card was primary, promote another saved card.
    if v_was_primary then
        select id
        into v_next_card_id
        from public.bank_cards
        where user_id = v_user_id
        order by id
        limit 1
        for update;

        if v_next_card_id is not null then
            update public.bank_cards
            set is_primary = true
            where id = v_next_card_id
              and user_id = v_user_id;
        end if;
    end if;
end;
$$;


ALTER FUNCTION "public"."delete_bank_card_atomic"("p_card_id" "uuid") OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."get_weekly_wallet_credits"() RETURNS TABLE("day_offset" integer, "weekday_number" integer, "amount" numeric, "is_today" boolean)
    LANGUAGE "sql" STABLE
    SET "search_path" TO 'public'
    AS $$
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
        coalesce(sum(transactions.amount), 0)::numeric,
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


ALTER FUNCTION "public"."get_weekly_wallet_credits"() OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."handle_new_user"() RETURNS "trigger"
    LANGUAGE "plpgsql" SECURITY DEFINER
    AS $$
BEGIN
  INSERT INTO public.profiles (id, name, rating, trips, phone)
  VALUES (
    NEW.id,
    COALESCE(NEW.raw_user_meta_data->>'full_name', NEW.raw_user_meta_data->>'name', 'Foydalanuvchi'),
    5.0,
    0,
    NEW.phone
  )
  ON CONFLICT (id) DO NOTHING;
  RETURN NEW;
END;
$$;


ALTER FUNCTION "public"."handle_new_user"() OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."handle_new_user_wallet"() RETURNS "trigger"
    LANGUAGE "plpgsql" SECURITY DEFINER
    AS $$
BEGIN
    INSERT INTO public.wallets (user_id, balance, currency)
    VALUES (NEW.id, 0.00, 'UZS');
    RETURN NEW;
END;
$$;


ALTER FUNCTION "public"."handle_new_user_wallet"() OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."resolve_demo_topup"("p_payment_id" "uuid", "p_outcome" "text") RETURNS "text"
    LANGUAGE "plpgsql" SECURITY DEFINER
    SET "search_path" TO 'public'
    AS $$
declare
    v_user_id uuid := auth.uid();
    v_payment public.demo_topup_payments%rowtype;
    v_new_status text;
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;

    if p_outcome not in ('APPROVE', 'DECLINE', 'CANCEL') then
        raise exception 'Outcome must be APPROVE, DECLINE, or CANCEL';
    end if;

    v_new_status := case p_outcome
        when 'APPROVE' then 'COMPLETED'
        when 'DECLINE' then 'DECLINED'
        when 'CANCEL' then 'CANCELLED'
    end;

    select *
    into v_payment
    from public.demo_topup_payments
    where id = p_payment_id
      and user_id = v_user_id
    for update;

    if not found then
        -- A retry of a decline/cancel is harmless after its row was deleted.
        if p_outcome in ('DECLINE', 'CANCEL') then
            return v_new_status;
        end if;

        raise exception 'Demo payment not found for this account';
    end if;

    -- A retry of an approval must not credit the wallet twice.
    if v_payment.status = 'COMPLETED' and p_outcome = 'APPROVE' then
        return 'COMPLETED';
    end if;

    if v_payment.status <> 'PENDING' then
        raise exception 'Demo payment has already been resolved';
    end if;

    if p_outcome = 'APPROVE' then
        perform id
        from public.wallets
        where id = v_payment.wallet_id
          and user_id = v_user_id
        for update;

        if not found then
            raise exception 'Wallet not found';
        end if;

        update public.wallets
        set balance = balance + v_payment.amount
        where id = v_payment.wallet_id
          and user_id = v_user_id;

        update public.wallet_transactions
        set status = 'COMPLETED'
        where id = v_payment.transaction_id
          and user_id = v_user_id;

        update public.demo_topup_payments
        set status = 'COMPLETED',
            resolved_at = now()
        where id = p_payment_id
          and user_id = v_user_id;

        return 'COMPLETED';
    end if;

    -- Declined/cancelled attempts should not remain in either table.
    delete from public.demo_topup_payments
    where id = p_payment_id
      and user_id = v_user_id;

    delete from public.wallet_transactions
    where id = v_payment.transaction_id
      and user_id = v_user_id;

    return v_new_status;
end;
$$;


ALTER FUNCTION "public"."resolve_demo_topup"("p_payment_id" "uuid", "p_outcome" "text") OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."set_primary_bank_card_atomic"("p_card_id" "uuid") RETURNS "void"
    LANGUAGE "plpgsql" SECURITY DEFINER
    SET "search_path" TO 'public'
    AS $$
declare
    v_user_id uuid := auth.uid();
begin
    if v_user_id is null then
        raise exception 'User not authenticated';
    end if;

    -- Serialize card changes for this user.
    perform id
    from public.wallets
    where user_id = v_user_id
    for update;

    if not found then
        raise exception 'Wallet not found';
    end if;

    -- Confirm the requested card belongs to this user.
    perform 1
    from public.bank_cards
    where id = p_card_id
      and user_id = v_user_id
    for update;

    if not found then
        raise exception 'Card not found for this account';
    end if;

    -- Clear the current primary, then select the requested card.
    update public.bank_cards
    set is_primary = false
    where user_id = v_user_id;

    update public.bank_cards
    set is_primary = true
    where id = p_card_id
      and user_id = v_user_id;
end;
$$;


ALTER FUNCTION "public"."set_primary_bank_card_atomic"("p_card_id" "uuid") OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."update_cargo_issues_updated_at"() RETURNS "trigger"
    LANGUAGE "plpgsql"
    AS $$
BEGIN
    NEW.updated_at = timezone('utc'::text, now());
    RETURN NEW;
END;
$$;


ALTER FUNCTION "public"."update_cargo_issues_updated_at"() OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."update_progress_on_location_change"() RETURNS "trigger"
    LANGUAGE "plpgsql"
    AS $$
BEGIN 
  NEW.progress := calculate_cargo_progress(
    NEW.current_lat,
    NEW.current_lng,
    NEW.origin_lat,
    NEW.origin_lng,
    NEW.dest_lat,
    NEW.dest_lng
  );
  RETURN NEW;
END;
$$;


ALTER FUNCTION "public"."update_progress_on_location_change"() OWNER TO "postgres";


CREATE OR REPLACE FUNCTION "public"."wallet_withdraw_atomic"("p_amount" numeric, "p_card_id" "uuid") RETURNS "void"
    LANGUAGE "plpgsql" SECURITY DEFINER
    AS $$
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
     -- Lock the wallet row so simultaneous withdrawals cannot spend
    -- the same balance.
    select id, balance
    into v_wallet_id, v_balance
    from public.wallets
    where user_id = v_user_id
    for update;

    if v_wallet_id is null then
        raise exception 'Wallet not found';
    end if;

    -- Only allow withdrawal to a card saved by this user.
    select masked_pan
    into v_card_label
    from public.bank_cards
    where id = p_card_id
      and user_id = v_user_id
    for update;

    if not found then
        raise exception 'Card not found for this account';
    end if;

    if v_balance < p_amount then
        raise exception 'Insufficient funds';
    end if;

    -- Deduct the amount and record the pending withdrawal together.
    update public.wallets
    set balance = v_balance - p_amount
    where id = v_wallet_id;

    insert into public.wallet_transactions (
        wallet_id,
        user_id,
        title,
        amount,
        type,
        status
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


ALTER FUNCTION "public"."wallet_withdraw_atomic"("p_amount" numeric, "p_card_id" "uuid") OWNER TO "postgres";

SET default_tablespace = '';

SET default_table_access_method = "heap";


CREATE TABLE IF NOT EXISTS "public"."bank_cards" (
    "id" "uuid" DEFAULT "gen_random_uuid"() NOT NULL,
    "user_id" "uuid" NOT NULL,
    "masked_pan" "text" NOT NULL,
    "cardholder_name" "text",
    "expiry_date" "text" NOT NULL,
    "card_type" "text" NOT NULL,
    "is_primary" boolean DEFAULT false,
    "created_at" timestamp with time zone DEFAULT "timezone"('utc'::"text", "now"()) NOT NULL
);


ALTER TABLE "public"."bank_cards" OWNER TO "postgres";


CREATE TABLE IF NOT EXISTS "public"."cargo_issues" (
    "id" "uuid" DEFAULT "gen_random_uuid"() NOT NULL,
    "cargo_id" "text" NOT NULL,
    "driver_id" "uuid" DEFAULT "auth"."uid"(),
    "reason" "text" NOT NULL,
    "description" "text",
    "status" "public"."issue_status" DEFAULT 'open'::"public"."issue_status" NOT NULL,
    "created_at" timestamp with time zone DEFAULT "timezone"('utc'::"text", "now"()) NOT NULL,
    "updated_at" timestamp with time zone DEFAULT "timezone"('utc'::"text", "now"()) NOT NULL
);


ALTER TABLE "public"."cargo_issues" OWNER TO "postgres";


CREATE TABLE IF NOT EXISTS "public"."cargos" (
    "id" "uuid" DEFAULT "gen_random_uuid"() NOT NULL,
    "from_city" "text" NOT NULL,
    "from_date" "text",
    "to_city" "text" NOT NULL,
    "to_date" "text",
    "distance" integer,
    "transport_type" "text" NOT NULL,
    "weight" double precision NOT NULL,
    "volume" double precision NOT NULL,
    "price" double precision NOT NULL,
    "created_at" timestamp with time zone DEFAULT "timezone"('utc'::"text", "now"()) NOT NULL,
    "cargo_type" "text" DEFAULT 'Mebel'::"text",
    "payment_type" "text" DEFAULT 'Naqd pul'::"text",
    "status" "text" DEFAULT 'available'::"text",
    "accepted_by" "uuid",
    "client_id" "uuid",
    "notes" "text",
    "progress" double precision DEFAULT 0.0,
    "current_lat" double precision,
    "current_lng" double precision,
    "origin_lat" double precision,
    "origin_lng" double precision,
    "dest_lat" double precision,
    "dest_lng" double precision
);

ALTER TABLE ONLY "public"."cargos" REPLICA IDENTITY FULL;


ALTER TABLE "public"."cargos" OWNER TO "postgres";


CREATE TABLE IF NOT EXISTS "public"."demo_topup_payments" (
    "id" "uuid" NOT NULL,
    "user_id" "uuid" NOT NULL,
    "wallet_id" "uuid" NOT NULL,
    "transaction_id" "uuid" NOT NULL,
    "provider" "text" NOT NULL,
    "amount" numeric NOT NULL,
    "demo_reference" "text" NOT NULL,
    "status" "text" NOT NULL,
    "created_at" timestamp with time zone DEFAULT "now"() NOT NULL,
    "resolved_at" timestamp with time zone,
    CONSTRAINT "demo_topup_payments_amount_check" CHECK ((("amount" >= (5000)::numeric) AND ("amount" <= (50000000)::numeric))),
    CONSTRAINT "demo_topup_payments_provider_check" CHECK (("provider" = ANY (ARRAY['CLICK'::"text", 'PAYME'::"text", 'UZUM'::"text"]))),
    CONSTRAINT "demo_topup_payments_status_check" CHECK (("status" = ANY (ARRAY['PENDING'::"text", 'COMPLETED'::"text", 'DECLINED'::"text", 'CANCELLED'::"text"])))
);


ALTER TABLE "public"."demo_topup_payments" OWNER TO "postgres";


CREATE TABLE IF NOT EXISTS "public"."profiles" (
    "id" "uuid" DEFAULT "gen_random_uuid"() NOT NULL,
    "name" "text" NOT NULL,
    "rating" numeric DEFAULT 5.0,
    "trips" integer DEFAULT 0,
    "phone" "text",
    "created_at" timestamp with time zone DEFAULT "timezone"('utc'::"text", "now"()) NOT NULL
);


ALTER TABLE "public"."profiles" OWNER TO "postgres";


CREATE TABLE IF NOT EXISTS "public"."wallet_transactions" (
    "id" "uuid" DEFAULT "gen_random_uuid"() NOT NULL,
    "wallet_id" "uuid" NOT NULL,
    "user_id" "uuid" NOT NULL,
    "title" character varying(255) NOT NULL,
    "amount" numeric(15,2) NOT NULL,
    "type" character varying(20) NOT NULL,
    "status" character varying(20) DEFAULT 'COMPLETED'::character varying NOT NULL,
    "category" character varying(50) DEFAULT 'OTHER'::character varying,
    "reference_id" character varying(100),
    "created_at" timestamp with time zone DEFAULT "now"() NOT NULL
);


ALTER TABLE "public"."wallet_transactions" OWNER TO "postgres";


CREATE TABLE IF NOT EXISTS "public"."wallets" (
    "id" "uuid" DEFAULT "gen_random_uuid"() NOT NULL,
    "user_id" "uuid" NOT NULL,
    "balance" numeric(15,2) DEFAULT 0.00 NOT NULL,
    "currency" character varying(10) DEFAULT 'UZS'::character varying NOT NULL,
    "created_at" timestamp with time zone DEFAULT "now"() NOT NULL,
    "updated_at" timestamp with time zone DEFAULT "now"() NOT NULL
);


ALTER TABLE "public"."wallets" OWNER TO "postgres";


ALTER TABLE ONLY "public"."bank_cards"
    ADD CONSTRAINT "bank_cards_pkey" PRIMARY KEY ("id");



ALTER TABLE ONLY "public"."cargo_issues"
    ADD CONSTRAINT "cargo_issues_pkey" PRIMARY KEY ("id");



ALTER TABLE ONLY "public"."cargos"
    ADD CONSTRAINT "cargos_pkey" PRIMARY KEY ("id");



ALTER TABLE ONLY "public"."demo_topup_payments"
    ADD CONSTRAINT "demo_topup_payments_demo_reference_key" UNIQUE ("demo_reference");



ALTER TABLE ONLY "public"."demo_topup_payments"
    ADD CONSTRAINT "demo_topup_payments_pkey" PRIMARY KEY ("id");



ALTER TABLE ONLY "public"."demo_topup_payments"
    ADD CONSTRAINT "demo_topup_payments_transaction_id_key" UNIQUE ("transaction_id");



ALTER TABLE ONLY "public"."profiles"
    ADD CONSTRAINT "profiles_pkey" PRIMARY KEY ("id");



ALTER TABLE ONLY "public"."wallet_transactions"
    ADD CONSTRAINT "wallet_transactions_pkey" PRIMARY KEY ("id");



ALTER TABLE ONLY "public"."wallets"
    ADD CONSTRAINT "wallets_pkey" PRIMARY KEY ("id");



ALTER TABLE ONLY "public"."wallets"
    ADD CONSTRAINT "wallets_user_id_key" UNIQUE ("user_id");



CREATE INDEX "idx_cargo_issues_cargo_id" ON "public"."cargo_issues" USING "btree" ("cargo_id");



CREATE INDEX "idx_cargo_issues_driver_id" ON "public"."cargo_issues" USING "btree" ("driver_id");



CREATE OR REPLACE TRIGGER "tr_cargo_issues_updated_at" BEFORE UPDATE ON "public"."cargo_issues" FOR EACH ROW EXECUTE FUNCTION "public"."update_cargo_issues_updated_at"();



CREATE OR REPLACE TRIGGER "trigger_update_cargo_progress" BEFORE INSERT OR UPDATE ON "public"."cargos" FOR EACH ROW EXECUTE FUNCTION "public"."update_progress_on_location_change"();



ALTER TABLE ONLY "public"."bank_cards"
    ADD CONSTRAINT "bank_cards_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "auth"."users"("id") ON DELETE CASCADE;



ALTER TABLE ONLY "public"."cargo_issues"
    ADD CONSTRAINT "cargo_issues_driver_id_fkey" FOREIGN KEY ("driver_id") REFERENCES "auth"."users"("id") ON DELETE SET NULL;



ALTER TABLE ONLY "public"."cargos"
    ADD CONSTRAINT "cargos_accepted_by_fkey" FOREIGN KEY ("accepted_by") REFERENCES "auth"."users"("id");



ALTER TABLE ONLY "public"."cargos"
    ADD CONSTRAINT "cargos_client_id_fkey" FOREIGN KEY ("client_id") REFERENCES "public"."profiles"("id") ON DELETE SET NULL;



ALTER TABLE ONLY "public"."demo_topup_payments"
    ADD CONSTRAINT "demo_topup_payments_transaction_id_fkey" FOREIGN KEY ("transaction_id") REFERENCES "public"."wallet_transactions"("id") ON DELETE CASCADE;



ALTER TABLE ONLY "public"."demo_topup_payments"
    ADD CONSTRAINT "demo_topup_payments_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "auth"."users"("id") ON DELETE CASCADE;



ALTER TABLE ONLY "public"."demo_topup_payments"
    ADD CONSTRAINT "demo_topup_payments_wallet_id_fkey" FOREIGN KEY ("wallet_id") REFERENCES "public"."wallets"("id") ON DELETE CASCADE;



ALTER TABLE ONLY "public"."wallet_transactions"
    ADD CONSTRAINT "wallet_transactions_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "auth"."users"("id") ON DELETE CASCADE;



ALTER TABLE ONLY "public"."wallet_transactions"
    ADD CONSTRAINT "wallet_transactions_wallet_id_fkey" FOREIGN KEY ("wallet_id") REFERENCES "public"."wallets"("id") ON DELETE CASCADE;



ALTER TABLE ONLY "public"."wallets"
    ADD CONSTRAINT "wallets_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "auth"."users"("id") ON DELETE CASCADE;



CREATE POLICY "Allow public read access" ON "public"."profiles" FOR SELECT USING (true);



CREATE POLICY "Drivers can report issues" ON "public"."cargo_issues" FOR INSERT TO "authenticated" WITH CHECK ((("auth"."uid"() IS NOT NULL) AND (("driver_id" = "auth"."uid"()) OR ("driver_id" IS NULL))));



CREATE POLICY "Drivers can view their own reported issues" ON "public"."cargo_issues" FOR SELECT TO "authenticated" USING (("auth"."uid"() = "driver_id"));



CREATE POLICY "Hamma yuklarni ko'ra oladi" ON "public"."cargos" FOR SELECT USING (true);



CREATE POLICY "Update" ON "public"."cargos" FOR UPDATE USING (true) WITH CHECK (true);



CREATE POLICY "Users can access own transactions" ON "public"."wallet_transactions" FOR SELECT USING (("auth"."uid"() = "user_id"));



CREATE POLICY "Users can access own wallet" ON "public"."wallets" USING (("auth"."uid"() = "user_id"));



ALTER TABLE "public"."cargo_issues" ENABLE ROW LEVEL SECURITY;


ALTER TABLE "public"."demo_topup_payments" ENABLE ROW LEVEL SECURITY;


ALTER TABLE "public"."wallet_transactions" ENABLE ROW LEVEL SECURITY;


ALTER TABLE "public"."wallets" ENABLE ROW LEVEL SECURITY;


GRANT USAGE ON SCHEMA "public" TO "postgres";
GRANT USAGE ON SCHEMA "public" TO "anon";
GRANT USAGE ON SCHEMA "public" TO "authenticated";
GRANT USAGE ON SCHEMA "public" TO "service_role";



REVOKE ALL ON FUNCTION "public"."add_bank_card_atomic"("p_card_id" "uuid", "p_masked_pan" "text", "p_cardholder_name" "text", "p_expiry_date" "text", "p_card_type" "text") FROM PUBLIC;
GRANT ALL ON FUNCTION "public"."add_bank_card_atomic"("p_card_id" "uuid", "p_masked_pan" "text", "p_cardholder_name" "text", "p_expiry_date" "text", "p_card_type" "text") TO "authenticated";
GRANT ALL ON FUNCTION "public"."add_bank_card_atomic"("p_card_id" "uuid", "p_masked_pan" "text", "p_cardholder_name" "text", "p_expiry_date" "text", "p_card_type" "text") TO "service_role";



GRANT ALL ON FUNCTION "public"."calculate_cargo_progress"("p_driver_lat" double precision, "p_driver_lng" double precision, "p_origin_lat" double precision, "p_origin_lng" double precision, "p_dest_lat" double precision, "p_dest_lng" double precision) TO "anon";
GRANT ALL ON FUNCTION "public"."calculate_cargo_progress"("p_driver_lat" double precision, "p_driver_lng" double precision, "p_origin_lat" double precision, "p_origin_lng" double precision, "p_dest_lat" double precision, "p_dest_lng" double precision) TO "authenticated";
GRANT ALL ON FUNCTION "public"."calculate_cargo_progress"("p_driver_lat" double precision, "p_driver_lng" double precision, "p_origin_lat" double precision, "p_origin_lng" double precision, "p_dest_lat" double precision, "p_dest_lng" double precision) TO "service_role";



REVOKE ALL ON FUNCTION "public"."create_demo_topup"("p_amount" numeric, "p_provider" "text") FROM PUBLIC;
GRANT ALL ON FUNCTION "public"."create_demo_topup"("p_amount" numeric, "p_provider" "text") TO "authenticated";
GRANT ALL ON FUNCTION "public"."create_demo_topup"("p_amount" numeric, "p_provider" "text") TO "service_role";



REVOKE ALL ON FUNCTION "public"."delete_bank_card_atomic"("p_card_id" "uuid") FROM PUBLIC;
GRANT ALL ON FUNCTION "public"."delete_bank_card_atomic"("p_card_id" "uuid") TO "authenticated";
GRANT ALL ON FUNCTION "public"."delete_bank_card_atomic"("p_card_id" "uuid") TO "service_role";



REVOKE ALL ON FUNCTION "public"."get_weekly_wallet_credits"() FROM PUBLIC;
GRANT ALL ON FUNCTION "public"."get_weekly_wallet_credits"() TO "authenticated";
GRANT ALL ON FUNCTION "public"."get_weekly_wallet_credits"() TO "service_role";



GRANT ALL ON FUNCTION "public"."handle_new_user"() TO "anon";
GRANT ALL ON FUNCTION "public"."handle_new_user"() TO "authenticated";
GRANT ALL ON FUNCTION "public"."handle_new_user"() TO "service_role";



GRANT ALL ON FUNCTION "public"."handle_new_user_wallet"() TO "anon";
GRANT ALL ON FUNCTION "public"."handle_new_user_wallet"() TO "authenticated";
GRANT ALL ON FUNCTION "public"."handle_new_user_wallet"() TO "service_role";



REVOKE ALL ON FUNCTION "public"."resolve_demo_topup"("p_payment_id" "uuid", "p_outcome" "text") FROM PUBLIC;
GRANT ALL ON FUNCTION "public"."resolve_demo_topup"("p_payment_id" "uuid", "p_outcome" "text") TO "authenticated";
GRANT ALL ON FUNCTION "public"."resolve_demo_topup"("p_payment_id" "uuid", "p_outcome" "text") TO "service_role";



REVOKE ALL ON FUNCTION "public"."set_primary_bank_card_atomic"("p_card_id" "uuid") FROM PUBLIC;
GRANT ALL ON FUNCTION "public"."set_primary_bank_card_atomic"("p_card_id" "uuid") TO "authenticated";
GRANT ALL ON FUNCTION "public"."set_primary_bank_card_atomic"("p_card_id" "uuid") TO "service_role";



GRANT ALL ON FUNCTION "public"."update_cargo_issues_updated_at"() TO "anon";
GRANT ALL ON FUNCTION "public"."update_cargo_issues_updated_at"() TO "authenticated";
GRANT ALL ON FUNCTION "public"."update_cargo_issues_updated_at"() TO "service_role";



GRANT ALL ON FUNCTION "public"."update_progress_on_location_change"() TO "anon";
GRANT ALL ON FUNCTION "public"."update_progress_on_location_change"() TO "authenticated";
GRANT ALL ON FUNCTION "public"."update_progress_on_location_change"() TO "service_role";



REVOKE ALL ON FUNCTION "public"."wallet_withdraw_atomic"("p_amount" numeric, "p_card_id" "uuid") FROM PUBLIC;
GRANT ALL ON FUNCTION "public"."wallet_withdraw_atomic"("p_amount" numeric, "p_card_id" "uuid") TO "authenticated";
GRANT ALL ON FUNCTION "public"."wallet_withdraw_atomic"("p_amount" numeric, "p_card_id" "uuid") TO "service_role";



GRANT SELECT,REFERENCES,TRIGGER,TRUNCATE,MAINTAIN ON TABLE "public"."bank_cards" TO "anon";
GRANT SELECT,REFERENCES,TRIGGER,TRUNCATE,MAINTAIN ON TABLE "public"."bank_cards" TO "authenticated";
GRANT ALL ON TABLE "public"."bank_cards" TO "service_role";



GRANT ALL ON TABLE "public"."cargo_issues" TO "anon";
GRANT ALL ON TABLE "public"."cargo_issues" TO "authenticated";
GRANT ALL ON TABLE "public"."cargo_issues" TO "service_role";



GRANT ALL ON TABLE "public"."cargos" TO "anon";
GRANT ALL ON TABLE "public"."cargos" TO "authenticated";
GRANT ALL ON TABLE "public"."cargos" TO "service_role";



GRANT ALL ON TABLE "public"."demo_topup_payments" TO "service_role";



GRANT ALL ON TABLE "public"."profiles" TO "anon";
GRANT ALL ON TABLE "public"."profiles" TO "authenticated";
GRANT ALL ON TABLE "public"."profiles" TO "service_role";



GRANT SELECT,REFERENCES,DELETE,TRIGGER,TRUNCATE,MAINTAIN,UPDATE ON TABLE "public"."wallet_transactions" TO "anon";
GRANT SELECT,REFERENCES,DELETE,TRIGGER,TRUNCATE,MAINTAIN,UPDATE ON TABLE "public"."wallet_transactions" TO "authenticated";
GRANT ALL ON TABLE "public"."wallet_transactions" TO "service_role";



GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,MAINTAIN ON TABLE "public"."wallets" TO "anon";
GRANT SELECT,INSERT,REFERENCES,DELETE,TRIGGER,TRUNCATE,MAINTAIN ON TABLE "public"."wallets" TO "authenticated";
GRANT ALL ON TABLE "public"."wallets" TO "service_role";



ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON SEQUENCES TO "postgres";
ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON SEQUENCES TO "anon";
ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON SEQUENCES TO "authenticated";
ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON SEQUENCES TO "service_role";






ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON FUNCTIONS TO "postgres";
ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON FUNCTIONS TO "anon";
ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON FUNCTIONS TO "authenticated";
ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON FUNCTIONS TO "service_role";






ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON TABLES TO "postgres";
ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON TABLES TO "anon";
ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON TABLES TO "authenticated";
ALTER DEFAULT PRIVILEGES FOR ROLE "postgres" IN SCHEMA "public" GRANT ALL ON TABLES TO "service_role";







