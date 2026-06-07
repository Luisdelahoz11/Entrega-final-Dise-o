--
-- PostgreSQL database dump
--

\restrict INZC9lM9gTYvjzdE3n0Z5UUTWnBnYvNDsYdSGeyp5TabNP8gksXqv4AvdTJsPnA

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
-- Name: update_timestamp(); Type: FUNCTION; Schema: public; Owner: duban
--

CREATE FUNCTION public.update_timestamp() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    NEW.fecha_actualizacion = NOW();
    RETURN NEW;
END;
$$;


ALTER FUNCTION public.update_timestamp() OWNER TO duban;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: bicicleta; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.bicicleta (
    id_bicicleta integer NOT NULL,
    color character varying(50) NOT NULL,
    modelo character varying(100) NOT NULL,
    tipo character varying(20) NOT NULL,
    estado_vinculativo character varying(25) NOT NULL,
    estado_operativo character varying(25) NOT NULL,
    id_estacion integer NOT NULL,
    direccion_imagen text,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por integer,
    actualizado_por integer,
    CONSTRAINT chk_estado_operativo CHECK (((estado_operativo)::text = ANY ((ARRAY['Disponible'::character varying, 'Ocupada'::character varying, 'En mantenimiento'::character varying, 'Retirada'::character varying])::text[]))),
    CONSTRAINT chk_estado_vinculativo CHECK (((estado_vinculativo)::text = ANY ((ARRAY['Pendiente'::character varying, 'Aceptada'::character varying, 'Rechazada'::character varying, 'no vinculado'::character varying])::text[]))),
    CONSTRAINT chk_tipo_bici CHECK (((tipo)::text = ANY ((ARRAY['montana'::character varying, 'electrica'::character varying, 'urbana'::character varying])::text[])))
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
-- Name: deliveries; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.deliveries (
    delivery_id character varying(50) NOT NULL,
    rider_id character varying(50),
    status character varying(20) DEFAULT 'PENDIENTE'::character varying,
    bike_id character varying(50),
    client_id character varying(50),
    client_name character varying(100),
    dest_address text,
    dest_lat numeric,
    dest_lng numeric,
    estimated_arrival timestamp without time zone,
    updated_at timestamp without time zone,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.deliveries OWNER TO duban;

--
-- Name: estacion; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.estacion (
    id_estacion integer NOT NULL,
    capacidadmaxima integer NOT NULL,
    direccion character varying(255) NOT NULL,
    estado character varying(50) DEFAULT 'Activa'::character varying,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por integer,
    actualizado_por integer
);


ALTER TABLE public.estacion OWNER TO duban;

--
-- Name: estacion_id_estacion_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.estacion_id_estacion_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.estacion_id_estacion_seq OWNER TO duban;

--
-- Name: estacion_id_estacion_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.estacion_id_estacion_seq OWNED BY public.estacion.id_estacion;


--
-- Name: riders; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.riders (
    rider_id character varying(50) NOT NULL,
    name character varying(100),
    phone character varying(20),
    status character varying(20) DEFAULT 'ACTIVO'::character varying
);


ALTER TABLE public.riders OWNER TO duban;

--
-- Name: bicicleta id_bicicleta; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.bicicleta ALTER COLUMN id_bicicleta SET DEFAULT nextval('public.bicicleta_id_bicicleta_seq'::regclass);


--
-- Name: estacion id_estacion; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.estacion ALTER COLUMN id_estacion SET DEFAULT nextval('public.estacion_id_estacion_seq'::regclass);


--
-- Data for Name: bicicleta; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.bicicleta (id_bicicleta, color, modelo, tipo, estado_vinculativo, estado_operativo, id_estacion, direccion_imagen, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por) FROM stdin;
1	Roja	GW-2026	urbana	Aceptada	Disponible	1	\N	2026-06-04 23:58:07.663001	2026-06-04 23:58:07.663001	\N	\N
\.


--
-- Data for Name: deliveries; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.deliveries (delivery_id, rider_id, status, bike_id, client_id, client_name, dest_address, dest_lat, dest_lng, estimated_arrival, updated_at, created_at) FROM stdin;
\.


--
-- Data for Name: estacion; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.estacion (id_estacion, capacidadmaxima, direccion, estado, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por) FROM stdin;
1	10	Calle 72 #45-12	Activa	2026-06-04 17:52:40.786269	2026-06-04 17:52:40.786269	\N	\N
2	15	Carrera 15 #80-10	Activa	2026-06-04 17:52:40.786269	2026-06-04 17:52:40.786269	\N	\N
3	8	Calle 100 #11-20	Activa	2026-06-04 17:52:40.786269	2026-06-04 17:52:40.786269	\N	\N
\.


--
-- Data for Name: riders; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.riders (rider_id, name, phone, status) FROM stdin;
RIDER_01	Carlos Reparto	3001234567	ACTIVO
\.


--
-- Name: bicicleta_id_bicicleta_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.bicicleta_id_bicicleta_seq', 1, false);


--
-- Name: estacion_id_estacion_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.estacion_id_estacion_seq', 3, true);


--
-- Name: bicicleta bicicleta_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.bicicleta
    ADD CONSTRAINT bicicleta_pkey PRIMARY KEY (id_bicicleta);


--
-- Name: deliveries deliveries_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.deliveries
    ADD CONSTRAINT deliveries_pkey PRIMARY KEY (delivery_id);


--
-- Name: estacion estacion_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.estacion
    ADD CONSTRAINT estacion_pkey PRIMARY KEY (id_estacion);


--
-- Name: riders riders_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.riders
    ADD CONSTRAINT riders_pkey PRIMARY KEY (rider_id);


--
-- Name: bicicleta trg_actualizar_fecha_bici; Type: TRIGGER; Schema: public; Owner: duban
--

CREATE TRIGGER trg_actualizar_fecha_bici BEFORE UPDATE ON public.bicicleta FOR EACH ROW EXECUTE FUNCTION public.update_timestamp();


--
-- Name: estacion trg_actualizar_fecha_estacion; Type: TRIGGER; Schema: public; Owner: duban
--

CREATE TRIGGER trg_actualizar_fecha_estacion BEFORE UPDATE ON public.estacion FOR EACH ROW EXECUTE FUNCTION public.update_timestamp();


--
-- Name: deliveries deliveries_rider_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.deliveries
    ADD CONSTRAINT deliveries_rider_id_fkey FOREIGN KEY (rider_id) REFERENCES public.riders(rider_id);


--
-- Name: bicicleta fk_bicicleta_estacion; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.bicicleta
    ADD CONSTRAINT fk_bicicleta_estacion FOREIGN KEY (id_estacion) REFERENCES public.estacion(id_estacion) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict INZC9lM9gTYvjzdE3n0Z5UUTWnBnYvNDsYdSGeyp5TabNP8gksXqv4AvdTJsPnA

