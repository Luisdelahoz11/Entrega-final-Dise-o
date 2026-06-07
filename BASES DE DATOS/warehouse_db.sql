--
-- PostgreSQL database dump
--

\restrict TiAIbenx7yUbuxJD5DCdPFERVFUat8vjP1yCZv5OSKdcOo0hQy4Xb5AdOeIfy2R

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

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: novedades; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.novedades (
    id integer NOT NULL,
    user_id character varying(60) NOT NULL,
    role character varying(30) DEFAULT 'ALMACEN'::character varying NOT NULL,
    title character varying(200) NOT NULL,
    description text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.novedades OWNER TO duban;

--
-- Name: novedades_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.novedades_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.novedades_id_seq OWNER TO duban;

--
-- Name: novedades_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.novedades_id_seq OWNED BY public.novedades.id;


--
-- Name: part_orders; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.part_orders (
    id integer NOT NULL,
    part_id integer NOT NULL,
    mechanic_id character varying(60) NOT NULL,
    maintenance_id character varying(60),
    quantity integer NOT NULL,
    status character varying(20) DEFAULT 'PENDIENTE'::character varying NOT NULL,
    delivered_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT chk_order_status CHECK (((status)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'ENTREGADO'::character varying, 'CONFIRMADO'::character varying, 'CANCELADO'::character varying])::text[]))),
    CONSTRAINT part_orders_quantity_check CHECK ((quantity > 0))
);


ALTER TABLE public.part_orders OWNER TO duban;

--
-- Name: part_orders_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.part_orders_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.part_orders_id_seq OWNER TO duban;

--
-- Name: part_orders_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.part_orders_id_seq OWNED BY public.part_orders.id;


--
-- Name: part_requests; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.part_requests (
    id integer NOT NULL,
    name character varying(150) NOT NULL,
    description text,
    category character varying(80),
    status character varying(20) DEFAULT 'PENDIENTE'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT chk_request_status CHECK (((status)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'APROBADO'::character varying, 'RECHAZADO'::character varying])::text[])))
);


ALTER TABLE public.part_requests OWNER TO duban;

--
-- Name: part_requests_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.part_requests_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.part_requests_id_seq OWNER TO duban;

--
-- Name: part_requests_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.part_requests_id_seq OWNED BY public.part_requests.id;


--
-- Name: parts; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.parts (
    id integer NOT NULL,
    name character varying(150) NOT NULL,
    code character varying(60),
    category character varying(80),
    description text,
    current_stock integer DEFAULT 0 NOT NULL,
    minimum_stock integer DEFAULT 5 NOT NULL,
    unit character varying(30) DEFAULT 'unidades'::character varying NOT NULL,
    unit_price numeric(12,2) DEFAULT 0 NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.parts OWNER TO duban;

--
-- Name: parts_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.parts_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.parts_id_seq OWNER TO duban;

--
-- Name: parts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.parts_id_seq OWNED BY public.parts.id;


--
-- Name: stock_alerts; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.stock_alerts (
    id integer NOT NULL,
    part_id integer NOT NULL,
    status character varying(20) DEFAULT 'PENDIENTE'::character varying NOT NULL,
    triggered_at timestamp without time zone DEFAULT now() NOT NULL,
    resolved_at timestamp without time zone,
    CONSTRAINT chk_alert_status CHECK (((status)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'RESUELTA'::character varying])::text[])))
);


ALTER TABLE public.stock_alerts OWNER TO duban;

--
-- Name: stock_alerts_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.stock_alerts_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.stock_alerts_id_seq OWNER TO duban;

--
-- Name: stock_alerts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.stock_alerts_id_seq OWNED BY public.stock_alerts.id;


--
-- Name: novedades id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.novedades ALTER COLUMN id SET DEFAULT nextval('public.novedades_id_seq'::regclass);


--
-- Name: part_orders id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.part_orders ALTER COLUMN id SET DEFAULT nextval('public.part_orders_id_seq'::regclass);


--
-- Name: part_requests id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.part_requests ALTER COLUMN id SET DEFAULT nextval('public.part_requests_id_seq'::regclass);


--
-- Name: parts id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.parts ALTER COLUMN id SET DEFAULT nextval('public.parts_id_seq'::regclass);


--
-- Name: stock_alerts id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.stock_alerts ALTER COLUMN id SET DEFAULT nextval('public.stock_alerts_id_seq'::regclass);


--
-- Data for Name: novedades; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.novedades (id, user_id, role, title, description, created_at, updated_at) FROM stdin;
1	usr_almacen_01	ALMACEN	Retraso en entrega de llantas	El proveedor informó retraso de 5 días en el pedido de llantas 26".	2026-06-02 14:34:04.332057	2026-06-02 14:34:04.332057
\.


--
-- Data for Name: part_orders; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.part_orders (id, part_id, mechanic_id, maintenance_id, quantity, status, delivered_at) FROM stdin;
3	3	emp_012	mnt_045	2	ENTREGADO	2026-06-03 02:21:07.296152
4	1	emp_012	mnt_045	2	PENDIENTE	2026-06-04 12:36:45.099331
1	3	emp_012	mnt_045	2	CONFIRMADO	2026-06-02 14:34:04.330342
5	1	1	1	2	PENDIENTE	2026-06-04 15:52:24.414898
6	1	1	1	5	PENDIENTE	2026-06-05 02:01:21.910975
\.


--
-- Data for Name: part_requests; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.part_requests (id, name, description, category, status, created_at) FROM stdin;
1	Horquilla de suspensión 29"	Se necesita para bicicletas aro 29 que están llegando al taller	ESTRUCTURA	PENDIENTE	2026-06-02 14:34:04.333491
3	Horquilla 29 pulgadas	Para bicicletas de montaña aro 29	ESTRUCTURA	PENDIENTE	2026-06-03 02:17:37.962815
4	Llanta trasera 26 pulgadas	Llanta de repuesto para bicicletas urbanas aro 26	LLANTAS	PENDIENTE	2026-06-04 12:29:41.213255
\.


--
-- Data for Name: parts; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.parts (id, name, code, category, description, current_stock, minimum_stock, unit, unit_price, created_at, updated_at) FROM stdin;
4	Pastillas de freno	PFR-01	FRENOS	Pastillas de disco para MTB	6	8	pares	18000.00	2026-06-02 14:34:04.325145	2026-06-02 14:34:04.325145
5	Cadena 7 velocidades	CAD-7V	TRANSMISION	Cadena KMC para 7 velocidades	10	5	unidades	22000.00	2026-06-02 14:34:04.325145	2026-06-02 14:34:04.325145
6	Piñón trasero 7v	PIN-7V	TRANSMISION	Cassette 7 velocidades 11-28	4	3	unidades	35000.00	2026-06-02 14:34:04.325145	2026-06-02 14:34:04.325145
7	Cámara 26 x 1.95	CAM-26	RUEDAS	Cámara de aire válvula Schrader	20	10	unidades	7000.00	2026-06-02 14:34:04.325145	2026-06-02 14:34:04.325145
8	Aceite lubricante	ACE-LUB	MANTENIMIENTO	Aceite cadena 100ml	12	10	frascos	9500.00	2026-06-02 14:34:04.325145	2026-06-02 14:34:04.325145
9	Parche de cámara	PAR-CAM	RUEDAS	Kit de parches con pegamento	25	15	kits	3500.00	2026-06-02 14:34:04.325145	2026-06-02 14:34:04.325145
10	Manubrio aluminio	MAN-ALU	ESTRUCTURA	Manubrio recto 31.8mm	3	2	unidades	55000.00	2026-06-02 14:34:04.325145	2026-06-02 14:34:04.325145
2	Llanta trasera 26"	LLT-T-26	RUEDAS	Llanta de montaña aro 26 trasera	20	5	unidades	45000.00	2026-06-02 14:34:04.325145	2026-06-03 02:12:13.380048
3	Cable de freno delantero	CFR-D-01	FRENOS	Cable de freno para bicicleta urbana	1	10	unidades	8000.00	2026-06-02 14:34:04.325145	2026-06-03 02:21:07.279108
1	Llanta delantera 26"	LLT-D-26	RUEDAS	Llanta de montaña aro 26 delantera	11	5	unidades	45000.00	2026-06-02 14:34:04.325145	2026-06-05 02:01:21.894444
\.


--
-- Data for Name: stock_alerts; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.stock_alerts (id, part_id, status, triggered_at, resolved_at) FROM stdin;
2	4	PENDIENTE	2026-06-02 14:34:04.327836	\N
4	4	PENDIENTE	2026-06-03 01:17:57.532312	\N
1	2	RESUELTA	2026-06-02 14:34:04.327836	2026-06-03 02:12:55.191111
5	3	PENDIENTE	2026-06-03 02:16:23.349556	\N
3	2	RESUELTA	2026-06-03 01:17:57.532312	2026-06-04 12:32:28.223599
\.


--
-- Name: novedades_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.novedades_id_seq', 1, true);


--
-- Name: part_orders_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.part_orders_id_seq', 6, true);


--
-- Name: part_requests_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.part_requests_id_seq', 4, true);


--
-- Name: parts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.parts_id_seq', 11, true);


--
-- Name: stock_alerts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.stock_alerts_id_seq', 5, true);


--
-- Name: novedades novedades_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.novedades
    ADD CONSTRAINT novedades_pkey PRIMARY KEY (id);


--
-- Name: part_orders part_orders_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.part_orders
    ADD CONSTRAINT part_orders_pkey PRIMARY KEY (id);


--
-- Name: part_requests part_requests_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.part_requests
    ADD CONSTRAINT part_requests_pkey PRIMARY KEY (id);


--
-- Name: parts parts_code_key; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.parts
    ADD CONSTRAINT parts_code_key UNIQUE (code);


--
-- Name: parts parts_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.parts
    ADD CONSTRAINT parts_pkey PRIMARY KEY (id);


--
-- Name: stock_alerts stock_alerts_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.stock_alerts
    ADD CONSTRAINT stock_alerts_pkey PRIMARY KEY (id);


--
-- Name: idx_alerts_part_status; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_alerts_part_status ON public.stock_alerts USING btree (part_id, status);


--
-- Name: idx_novedades_user; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_novedades_user ON public.novedades USING btree (user_id);


--
-- Name: idx_orders_mechanic; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_orders_mechanic ON public.part_orders USING btree (mechanic_id);


--
-- Name: idx_orders_status; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_orders_status ON public.part_orders USING btree (status);


--
-- Name: idx_parts_category; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_parts_category ON public.parts USING btree (category);


--
-- Name: idx_parts_code; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_parts_code ON public.parts USING btree (code);


--
-- Name: idx_parts_name; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_parts_name ON public.parts USING btree (lower((name)::text));


--
-- Name: part_orders part_orders_part_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.part_orders
    ADD CONSTRAINT part_orders_part_id_fkey FOREIGN KEY (part_id) REFERENCES public.parts(id);


--
-- Name: stock_alerts stock_alerts_part_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.stock_alerts
    ADD CONSTRAINT stock_alerts_part_id_fkey FOREIGN KEY (part_id) REFERENCES public.parts(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict TiAIbenx7yUbuxJD5DCdPFERVFUat8vjP1yCZv5OSKdcOo0hQy4Xb5AdOeIfy2R

