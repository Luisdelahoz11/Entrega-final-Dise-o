--
-- PostgreSQL database dump
--

\restrict XNwaLafSShAgMeWApIJ8Ejtd8ApKQ4UijKeLpUikuaM4rbJqTCEILYI5MG63E0X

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
    CONSTRAINT chk_tipo_bicicleta_coherencia CHECK (((tipo)::text = ANY (ARRAY['montana'::text, 'electrica'::text, 'urbana'::text])))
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
-- Name: estacion; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.estacion (
    id_estacion integer NOT NULL,
    capacidadmaxima integer NOT NULL,
    direccion character varying(150) NOT NULL,
    estado character varying(50) NOT NULL,
    fecha_creacion timestamp without time zone NOT NULL,
    fecha_actualizacion timestamp without time zone,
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

COPY public.bicicleta (id_bicicleta, color, modelo, tipo, estado_vinculativo, estado_operativo, id_estacion, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por, direccion_imagen) FROM stdin;
1	rojo	GW MTB 29	montana	Aceptada	Ocupada	1	2026-04-16 12:09:21.761231	2026-06-03 23:16:50.625788	\N	1	\N
3	Roja	GW MTB	montana	Pendiente	En mantenimiento	1	2026-06-03 23:19:26.403379	\N	\N	\N	foto.jpg
2	rojo	GW MTB 34	urbana	Pendiente	Retirada	1	2026-04-16 12:15:42.084625	2026-06-03 23:21:10.097844	\N	\N	\N
\.


--
-- Data for Name: estacion; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.estacion (id_estacion, capacidadmaxima, direccion, estado, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por) FROM stdin;
1	20	Cra 46 #84 - Barranquilla	activa	2026-04-16 12:08:37.14303	\N	\N	\N
\.


--
-- Name: bicicleta_id_bicicleta_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.bicicleta_id_bicicleta_seq', 3, true);


--
-- Name: estacion_id_estacion_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.estacion_id_estacion_seq', 1, true);


--
-- Name: bicicleta bicicleta_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.bicicleta
    ADD CONSTRAINT bicicleta_pkey PRIMARY KEY (id_bicicleta);


--
-- Name: estacion estacion_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.estacion
    ADD CONSTRAINT estacion_pkey PRIMARY KEY (id_estacion);


--
-- Name: bicicleta fk_bicicleta_estacion; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.bicicleta
    ADD CONSTRAINT fk_bicicleta_estacion FOREIGN KEY (id_estacion) REFERENCES public.estacion(id_estacion) ON UPDATE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict XNwaLafSShAgMeWApIJ8Ejtd8ApKQ4UijKeLpUikuaM4rbJqTCEILYI5MG63E0X

