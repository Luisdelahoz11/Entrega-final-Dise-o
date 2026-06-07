--
-- PostgreSQL database dump
--

\restrict Yc7z7L5TbafRyE9HFFAgqm7fnusBZ40JJMU5masa80iV6Nv300kOyKXHP2ujfE2

-- Dumped from database version 16.11
-- Dumped by pg_dump version 16.11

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

--
-- Name: actualizar_balance_arrendador(); Type: FUNCTION; Schema: public; Owner: duban
--

CREATE FUNCTION public.actualizar_balance_arrendador() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    IF NEW.owner_id IS NOT NULL THEN
        INSERT INTO owner_balances (owner_id, total_earnings, total_costs, net_balance, last_updated)
        VALUES (
            NEW.owner_id,
            CASE WHEN NEW.type = 'INGRESO' THEN NEW.amount_cop ELSE 0 END,
            CASE WHEN NEW.type = 'EGRESO'  THEN NEW.amount_cop ELSE 0 END,
            CASE WHEN NEW.type = 'INGRESO' THEN NEW.amount_cop ELSE -NEW.amount_cop END,
            NOW()
        )
        ON CONFLICT (owner_id) DO UPDATE SET
            total_earnings = owner_balances.total_earnings +
                CASE WHEN NEW.type = 'INGRESO' THEN NEW.amount_cop ELSE 0 END,
            total_costs    = owner_balances.total_costs +
                CASE WHEN NEW.type = 'EGRESO'  THEN NEW.amount_cop ELSE 0 END,
            net_balance    = owner_balances.net_balance +
                CASE WHEN NEW.type = 'INGRESO' THEN NEW.amount_cop ELSE -NEW.amount_cop END,
            last_updated   = NOW();
    END IF;
    RETURN NEW;
END;
$$;


ALTER FUNCTION public.actualizar_balance_arrendador() OWNER TO duban;

--
-- Name: set_updated_at(); Type: FUNCTION; Schema: public; Owner: duban
--

CREATE FUNCTION public.set_updated_at() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$;


ALTER FUNCTION public.set_updated_at() OWNER TO duban;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: applied_promotions; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.applied_promotions (
    id integer NOT NULL,
    promotion_id integer NOT NULL,
    transaction_id integer NOT NULL,
    client_id character varying(60),
    original_amount bigint NOT NULL,
    final_amount bigint NOT NULL,
    applied_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.applied_promotions OWNER TO duban;

--
-- Name: applied_promotions_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.applied_promotions_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.applied_promotions_id_seq OWNER TO duban;

--
-- Name: applied_promotions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.applied_promotions_id_seq OWNED BY public.applied_promotions.id;


--
-- Name: ledger_entries; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.ledger_entries (
    id integer NOT NULL,
    type character varying(10) NOT NULL,
    reference character varying(100),
    client_id character varying(60),
    owner_id character varying(60),
    amount_cop bigint NOT NULL,
    description text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT chk_ledger_type CHECK (((type)::text = ANY ((ARRAY['INGRESO'::character varying, 'EGRESO'::character varying])::text[]))),
    CONSTRAINT ledger_entries_amount_cop_check CHECK ((amount_cop > 0))
);


ALTER TABLE public.ledger_entries OWNER TO duban;

--
-- Name: ledger_entries_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.ledger_entries_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.ledger_entries_id_seq OWNER TO duban;

--
-- Name: ledger_entries_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.ledger_entries_id_seq OWNED BY public.ledger_entries.id;


--
-- Name: owner_balances; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.owner_balances (
    owner_id character varying(60) NOT NULL,
    total_earnings bigint DEFAULT 0 NOT NULL,
    total_costs bigint DEFAULT 0 NOT NULL,
    net_balance bigint DEFAULT 0 NOT NULL,
    last_updated timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.owner_balances OWNER TO duban;

--
-- Name: promotions; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.promotions (
    id integer NOT NULL,
    code character varying(60) NOT NULL,
    description text,
    discount numeric(4,2) NOT NULL,
    min_amount bigint DEFAULT 0 NOT NULL,
    min_rentals integer DEFAULT 0 NOT NULL,
    valid_from timestamp without time zone,
    valid_until timestamp without time zone,
    active boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT promotions_discount_check CHECK (((discount > (0)::numeric) AND (discount < (1)::numeric)))
);


ALTER TABLE public.promotions OWNER TO duban;

--
-- Name: promotions_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.promotions_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.promotions_id_seq OWNER TO duban;

--
-- Name: promotions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.promotions_id_seq OWNED BY public.promotions.id;


--
-- Name: transactions; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.transactions (
    id integer NOT NULL,
    wompi_id character varying(100),
    reference character varying(100) NOT NULL,
    client_id character varying(60) NOT NULL,
    client_email character varying(150) NOT NULL,
    amount_cop bigint NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    payment_method character varying(40),
    promo_applied character varying(60),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone,
    CONSTRAINT chk_tx_status CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'DECLINED'::character varying, 'VOIDED'::character varying, 'ERROR'::character varying])::text[]))),
    CONSTRAINT transactions_amount_cop_check CHECK ((amount_cop > 0))
);


ALTER TABLE public.transactions OWNER TO duban;

--
-- Name: transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.transactions_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.transactions_id_seq OWNER TO duban;

--
-- Name: transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.transactions_id_seq OWNED BY public.transactions.id;


--
-- Name: applied_promotions id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.applied_promotions ALTER COLUMN id SET DEFAULT nextval('public.applied_promotions_id_seq'::regclass);


--
-- Name: ledger_entries id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.ledger_entries ALTER COLUMN id SET DEFAULT nextval('public.ledger_entries_id_seq'::regclass);


--
-- Name: promotions id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.promotions ALTER COLUMN id SET DEFAULT nextval('public.promotions_id_seq'::regclass);


--
-- Name: transactions id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.transactions ALTER COLUMN id SET DEFAULT nextval('public.transactions_id_seq'::regclass);


--
-- Data for Name: applied_promotions; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.applied_promotions (id, promotion_id, transaction_id, client_id, original_amount, final_amount, applied_at) FROM stdin;
\.


--
-- Data for Name: ledger_entries; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.ledger_entries (id, type, reference, client_id, owner_id, amount_cop, description, created_at) FROM stdin;
1	INGRESO	rnt_001	usr_cliente_01	arr_xyz	45000	Pago alquiler bicicleta Trek FX3	2026-06-02 14:34:38.696633
2	EGRESO	mnt_045	\N	arr_xyz	25000	Costo mantenimiento preventivo bicicleta bike_001	2026-06-02 14:34:38.696633
3	EGRESO	mnt_099	\N	arr_xyz	35000	Mantenimiento correctivo bici bike_005	2026-06-03 12:06:24.972758
4	EGRESO	mnt_200	\N	arr_xyz	40000	Mantenimiento correctivo bici bike_010	2026-06-04 02:59:22.307044
\.


--
-- Data for Name: owner_balances; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.owner_balances (owner_id, total_earnings, total_costs, net_balance, last_updated) FROM stdin;
arr_xyz	45000	175000	-130000	2026-06-04 02:59:22.346439
\.


--
-- Data for Name: promotions; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.promotions (id, code, description, discount, min_amount, min_rentals, valid_from, valid_until, active, created_at) FROM stdin;
2	FRECUENTE15	15% para clientes con más de 5 alquileres	0.15	0	5	2026-06-02 14:34:38.692352	2026-09-02 14:34:38.692352	t	2026-06-02 14:34:38.692352
3	VERANO20	20% en alquileres mayores a $80.000	0.20	80000	0	2026-06-02 14:34:38.692352	2026-08-02 14:34:38.692352	t	2026-06-02 14:34:38.692352
5	TEST50	50% prueba postman	0.50	0	0	2026-01-01 00:00:00	2027-12-31 23:59:59	t	2026-06-04 00:27:26.039518
1	BIENVENIDO10	Bienvenida actualizada 12%	0.12	0	0	2026-06-02 14:34:38.692352	2027-06-01 00:00:00	t	2026-06-02 14:34:38.692352
6	TEST51	50% prueba postman	0.50	0	0	2026-01-01 00:00:00	2027-12-31 23:59:59	t	2026-06-04 02:36:32.562944
4	PROMO_TEST	Prueba desde Postman	0.05	30000	0	2026-01-01 00:00:00	2026-12-31 23:59:59	f	2026-06-03 12:07:07.934508
\.


--
-- Data for Name: transactions; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.transactions (id, wompi_id, reference, client_id, client_email, amount_cop, status, payment_method, promo_applied, created_at, updated_at) FROM stdin;
1	1292-1602113476-10985	rnt_001	usr_cliente_01	carlos@mail.com	45000	APPROVED	CARD	\N	2026-06-02 14:34:38.694575	\N
2	12003134-1780505840-15597	rnt_002	usr_cliente_01	test@mail.com	40500	PENDING	CARD	BIENVENIDO10	2026-06-03 11:57:20.88405	\N
3	12003134-1780505943-63819	rnt_003	usr_cliente_01	test@mail.com	72000	PENDING	CARD	VERANO20	2026-06-03 11:59:04.490222	\N
4	12003134-1780559034-81179	rnt_100	usr_cliente_01	carlos@mail.com	22500	PENDING	CARD	TEST50	2026-06-04 02:43:55.440183	\N
5	12003134-1780559189-57871	rnt_101	usr_cliente_01	carlos@mail.com	45000	PENDING	CARD	TEST50	2026-06-04 02:46:30.237738	\N
6	12003134-1780606995-26119	rnt_102	usr_cliente_01	carlos@mail.com	22500	PENDING	CARD	TEST50	2026-06-04 16:03:16.392875	\N
\.


--
-- Name: applied_promotions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.applied_promotions_id_seq', 1, false);


--
-- Name: ledger_entries_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.ledger_entries_id_seq', 4, true);


--
-- Name: promotions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.promotions_id_seq', 6, true);


--
-- Name: transactions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.transactions_id_seq', 6, true);


--
-- Name: applied_promotions applied_promotions_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.applied_promotions
    ADD CONSTRAINT applied_promotions_pkey PRIMARY KEY (id);


--
-- Name: ledger_entries ledger_entries_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.ledger_entries
    ADD CONSTRAINT ledger_entries_pkey PRIMARY KEY (id);


--
-- Name: owner_balances owner_balances_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.owner_balances
    ADD CONSTRAINT owner_balances_pkey PRIMARY KEY (owner_id);


--
-- Name: promotions promotions_code_key; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.promotions
    ADD CONSTRAINT promotions_code_key UNIQUE (code);


--
-- Name: promotions promotions_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.promotions
    ADD CONSTRAINT promotions_pkey PRIMARY KEY (id);


--
-- Name: transactions transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT transactions_pkey PRIMARY KEY (id);


--
-- Name: transactions transactions_wompi_id_key; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT transactions_wompi_id_key UNIQUE (wompi_id);


--
-- Name: idx_applied_client; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_applied_client ON public.applied_promotions USING btree (client_id);


--
-- Name: idx_ledger_owner; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_ledger_owner ON public.ledger_entries USING btree (owner_id);


--
-- Name: idx_ledger_reference; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_ledger_reference ON public.ledger_entries USING btree (reference);


--
-- Name: idx_ledger_type_date; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_ledger_type_date ON public.ledger_entries USING btree (type, created_at);


--
-- Name: idx_promo_active; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_promo_active ON public.promotions USING btree (active, valid_from, valid_until);


--
-- Name: idx_promo_code; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_promo_code ON public.promotions USING btree (code);


--
-- Name: idx_tx_client; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_tx_client ON public.transactions USING btree (client_id);


--
-- Name: idx_tx_reference; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_tx_reference ON public.transactions USING btree (reference);


--
-- Name: idx_tx_status; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_tx_status ON public.transactions USING btree (status);


--
-- Name: idx_tx_wompi_id; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_tx_wompi_id ON public.transactions USING btree (wompi_id);


--
-- Name: ledger_entries trg_actualizar_balance; Type: TRIGGER; Schema: public; Owner: duban
--

CREATE TRIGGER trg_actualizar_balance AFTER INSERT ON public.ledger_entries FOR EACH ROW EXECUTE FUNCTION public.actualizar_balance_arrendador();


--
-- Name: transactions trg_tx_updated_at; Type: TRIGGER; Schema: public; Owner: duban
--

CREATE TRIGGER trg_tx_updated_at BEFORE UPDATE ON public.transactions FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


--
-- Name: applied_promotions applied_promotions_promotion_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.applied_promotions
    ADD CONSTRAINT applied_promotions_promotion_id_fkey FOREIGN KEY (promotion_id) REFERENCES public.promotions(id);


--
-- Name: applied_promotions applied_promotions_transaction_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.applied_promotions
    ADD CONSTRAINT applied_promotions_transaction_id_fkey FOREIGN KEY (transaction_id) REFERENCES public.transactions(id);


--
-- PostgreSQL database dump complete
--

\unrestrict Yc7z7L5TbafRyE9HFFAgqm7fnusBZ40JJMU5masa80iV6Nv300kOyKXHP2ujfE2

