--
-- PostgreSQL database dump
--

\restrict Si7DAmWwU5NqKbnuqIrlRvjJSziQ5hDYPZ0qoy1lLB8073fhDz2QWq3bkJ2hUXI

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
-- Name: bicicleta; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.bicicleta (
    id_bicicleta integer NOT NULL,
    color character varying(50) NOT NULL,
    modelo character varying(50) NOT NULL,
    tipo character varying(50) NOT NULL,
    estado_vinculativo character varying(50) NOT NULL,
    estado_operativo character varying(50) NOT NULL,
    id_estacion integer NOT NULL,
    fecha_creacion timestamp without time zone NOT NULL,
    fecha_actualizacion timestamp without time zone,
    creado_por integer,
    actualizado_por integer,
    direccion_imagen text,
    CONSTRAINT chk_estado_operativo CHECK (((estado_operativo)::text = ANY (ARRAY['Disponible'::text, 'Ocupada'::text, 'En mantenimiento'::text, 'Retirada'::text]))),
    CONSTRAINT chk_estado_vinculativo CHECK (((estado_vinculativo)::text = ANY (ARRAY['Pendiente'::text, 'Aceptada'::text, 'Rechazada'::text, 'no vinculado'::text]))),
    CONSTRAINT chk_tipo_bicicleta CHECK (((tipo)::text = ANY (ARRAY['montana'::text, 'electrica'::text, 'urbana'::text])))
);


ALTER TABLE public.bicicleta OWNER TO duban;

--
-- Name: bicicleta_id_bicicleta_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.bicicleta_id_bicicleta_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.bicicleta_id_bicicleta_seq OWNER TO duban;

--
-- Name: bicicleta_id_bicicleta_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.bicicleta_id_bicicleta_seq OWNED BY public.bicicleta.id_bicicleta;


--
-- Name: detallemantenimiento; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.detallemantenimiento (
    id_detalle_mantenimiento integer NOT NULL,
    id_mantenimiento integer NOT NULL,
    id_repuesto integer NOT NULL,
    descripcion text,
    cantidad integer NOT NULL
);


ALTER TABLE public.detallemantenimiento OWNER TO duban;

--
-- Name: detallemantenimiento_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.detallemantenimiento_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.detallemantenimiento_id_seq OWNER TO duban;

--
-- Name: detallemantenimiento_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.detallemantenimiento_id_seq OWNED BY public.detallemantenimiento.id_detalle_mantenimiento;


--
-- Name: mantenimiento; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.mantenimiento (
    id_mantenimiento integer NOT NULL,
    id_bicicleta integer NOT NULL,
    id_empleado integer NOT NULL,
    fecha_inicio date NOT NULL,
    fecha_fin date,
    observaciones text,
    resultado character varying(50),
    fecha_creacion timestamp without time zone NOT NULL,
    fecha_actualizacion timestamp without time zone,
    creado_por integer,
    actualizado_por integer
);


ALTER TABLE public.mantenimiento OWNER TO duban;

--
-- Name: mantenimiento_id_mantenimiento_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.mantenimiento_id_mantenimiento_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.mantenimiento_id_mantenimiento_seq OWNER TO duban;

--
-- Name: mantenimiento_id_mantenimiento_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.mantenimiento_id_mantenimiento_seq OWNED BY public.mantenimiento.id_mantenimiento;


--
-- Name: novedad; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.novedad (
    id_novedad integer NOT NULL,
    id_usuario integer NOT NULL,
    tipo_usuario character varying(50) NOT NULL,
    titulo character varying(150),
    descripcion text NOT NULL,
    estado character varying(50) DEFAULT 'Abierta'::character varying NOT NULL,
    fecha_creacion timestamp without time zone DEFAULT now() NOT NULL,
    fecha_actualizacion timestamp without time zone,
    creado_por integer,
    actualizado_por integer
);


ALTER TABLE public.novedad OWNER TO duban;

--
-- Name: novedad_id_novedad_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.novedad_id_novedad_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.novedad_id_novedad_seq OWNER TO duban;

--
-- Name: novedad_id_novedad_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.novedad_id_novedad_seq OWNED BY public.novedad.id_novedad;


--
-- Name: repuesto; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.repuesto (
    id_repuesto integer NOT NULL,
    nombre character varying(100) NOT NULL,
    id_precio integer NOT NULL,
    stock integer NOT NULL,
    stock_minimo integer NOT NULL,
    estado character varying(50) NOT NULL,
    fecha_creacion timestamp without time zone NOT NULL,
    fecha_actualizacion timestamp without time zone,
    creado_por integer,
    actualizado_por integer
);


ALTER TABLE public.repuesto OWNER TO duban;

--
-- Name: repuesto_id_repuesto_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.repuesto_id_repuesto_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.repuesto_id_repuesto_seq OWNER TO duban;

--
-- Name: repuesto_id_repuesto_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.repuesto_id_repuesto_seq OWNED BY public.repuesto.id_repuesto;


--
-- Name: bicicleta id_bicicleta; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.bicicleta ALTER COLUMN id_bicicleta SET DEFAULT nextval('public.bicicleta_id_bicicleta_seq'::regclass);


--
-- Name: detallemantenimiento id_detalle_mantenimiento; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.detallemantenimiento ALTER COLUMN id_detalle_mantenimiento SET DEFAULT nextval('public.detallemantenimiento_id_seq'::regclass);


--
-- Name: mantenimiento id_mantenimiento; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.mantenimiento ALTER COLUMN id_mantenimiento SET DEFAULT nextval('public.mantenimiento_id_mantenimiento_seq'::regclass);


--
-- Name: novedad id_novedad; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.novedad ALTER COLUMN id_novedad SET DEFAULT nextval('public.novedad_id_novedad_seq'::regclass);


--
-- Name: repuesto id_repuesto; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.repuesto ALTER COLUMN id_repuesto SET DEFAULT nextval('public.repuesto_id_repuesto_seq'::regclass);


--
-- Data for Name: bicicleta; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.bicicleta (id_bicicleta, color, modelo, tipo, estado_vinculativo, estado_operativo, id_estacion, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por, direccion_imagen) FROM stdin;
2	rojo	GW MTB 34	urbana	Pendiente	Disponible	1	2026-04-16 12:15:42.084625	\N	\N	\N	\N
1	rojo	GW MTB 29	montana	Pendiente	Disponible	1	2026-04-16 12:09:21.761231	2026-06-04 14:48:34.587072	\N	\N	\N
\.


--
-- Data for Name: detallemantenimiento; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.detallemantenimiento (id_detalle_mantenimiento, id_mantenimiento, id_repuesto, descripcion, cantidad) FROM stdin;
\.


--
-- Data for Name: mantenimiento; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.mantenimiento (id_mantenimiento, id_bicicleta, id_empleado, fecha_inicio, fecha_fin, observaciones, resultado, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por) FROM stdin;
1	1	5	2026-06-04	2026-06-04	Se ajustaron los frenos y se limpió la cadena.	Finalizado	2026-06-04 14:47:19.260083	2026-06-04 14:48:34.582997	5	5
\.


--
-- Data for Name: novedad; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.novedad (id_novedad, id_usuario, tipo_usuario, titulo, descripcion, estado, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por) FROM stdin;
\.


--
-- Data for Name: repuesto; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.repuesto (id_repuesto, nombre, id_precio, stock, stock_minimo, estado, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por) FROM stdin;
\.


--
-- Name: bicicleta_id_bicicleta_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.bicicleta_id_bicicleta_seq', 1, false);


--
-- Name: detallemantenimiento_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.detallemantenimiento_id_seq', 1, false);


--
-- Name: mantenimiento_id_mantenimiento_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.mantenimiento_id_mantenimiento_seq', 1, true);


--
-- Name: novedad_id_novedad_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.novedad_id_novedad_seq', 1, true);


--
-- Name: repuesto_id_repuesto_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.repuesto_id_repuesto_seq', 1, false);


--
-- Name: bicicleta bicicleta_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.bicicleta
    ADD CONSTRAINT bicicleta_pkey PRIMARY KEY (id_bicicleta);


--
-- Name: detallemantenimiento detallemantenimiento_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.detallemantenimiento
    ADD CONSTRAINT detallemantenimiento_pkey PRIMARY KEY (id_detalle_mantenimiento);


--
-- Name: mantenimiento mantenimiento_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.mantenimiento
    ADD CONSTRAINT mantenimiento_pkey PRIMARY KEY (id_mantenimiento);


--
-- Name: novedad novedad_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.novedad
    ADD CONSTRAINT novedad_pkey PRIMARY KEY (id_novedad);


--
-- Name: repuesto repuesto_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.repuesto
    ADD CONSTRAINT repuesto_pkey PRIMARY KEY (id_repuesto);


--
-- Name: detallemantenimiento fk_detalle_mantenimiento; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.detallemantenimiento
    ADD CONSTRAINT fk_detalle_mantenimiento FOREIGN KEY (id_mantenimiento) REFERENCES public.mantenimiento(id_mantenimiento) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: detallemantenimiento fk_detalle_repuesto; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.detallemantenimiento
    ADD CONSTRAINT fk_detalle_repuesto FOREIGN KEY (id_repuesto) REFERENCES public.repuesto(id_repuesto) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: mantenimiento fk_mantenimiento_bicicleta; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.mantenimiento
    ADD CONSTRAINT fk_mantenimiento_bicicleta FOREIGN KEY (id_bicicleta) REFERENCES public.bicicleta(id_bicicleta) ON UPDATE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict Si7DAmWwU5NqKbnuqIrlRvjJSziQ5hDYPZ0qoy1lLB8073fhDz2QWq3bkJ2hUXI

