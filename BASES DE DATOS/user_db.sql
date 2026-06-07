--
-- PostgreSQL database dump
--

\restrict cE84caykHGrLSh4cBSw3YcvfZ5WdxiKgTjhZQUAqkFJMCVTGFcVOehaqQasdB0R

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
-- Name: users; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    name character varying(150) NOT NULL,
    email character varying(180) NOT NULL,
    role character varying(50) DEFAULT 'CLIENTE'::character varying NOT NULL,
    phone character varying(20),
    address character varying(255),
    active boolean DEFAULT true NOT NULL,
    last_activity timestamp without time zone DEFAULT now(),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.users OWNER TO duban;

--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.users_id_seq OWNER TO duban;

--
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- Name: users id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.users (id, name, email, role, phone, address, active, last_activity, created_at) FROM stdin;
2	Admin General	admin@bikeshare.com	ADMIN	3159876543	Av. de las Américas 45	t	2026-06-03 01:03:27.547646	2026-02-24 01:03:27.547646
3	Carlos Pérez	carlos.perez@gmail.com	CLIENTE	3215555555	Diagonal 80 #22-10	t	2026-06-04 01:03:27.547646	2026-05-05 01:03:27.547646
4	Diana Gómez	diana.gomez@hotmail.com	CLIENTE	3104449988	Carrera 7 #45-90	t	2026-06-03 23:03:27.547646	2026-05-20 01:03:27.547646
5	Andrés Gómez	andres.gomez@bikeshare.com	MECANICO	3119998877	Calle 80 #15-30	t	2026-06-02 01:03:27.547646	2025-12-06 01:03:27.547646
6	Juan Torres	juan.torres@bikeshare.com	MECANICO	3128887766	Carrera 10 #20-40	t	2026-02-09 01:03:27.547646	2025-11-16 01:03:27.547646
7	Pedro Ruiz	pedro.ruiz@bikeshare.com	MECANICO	3147776655	Transversal 5 #100-12	t	2026-01-05 01:03:27.547646	2025-09-27 01:03:27.547646
8	Oscar Almacenista	oscar.almacen@bikeshare.com	ALMACEN	3186665544	Bodega Principal Central	t	2026-06-04 01:03:27.547646	2026-03-06 01:03:27.547646
9	Luis Repartidor	luis.express@bikeshare.com	REPARTIDOR	3195554433	Ruta Norte 34	t	2026-06-03 01:03:27.547646	2026-04-15 01:03:27.547646
1	Carlos Perez Actualizado	superadmin@bikeshare.com	SUPERADMIN	3001234567	Barranquilla	f	2026-06-04 01:06:33.784	2026-02-04 01:03:27.547646
11	Carlos Pérez	carlos@test.com	CLIENTE	\N	\N	t	2026-06-04 02:22:03.573	2026-06-04 02:22:03.573
12	Admin Almacén	admin@warehouse.com	ALMACEN	\N	\N	t	2026-06-04 12:04:14.332	2026-06-04 12:04:14.332
13	Mecanico Juan	juan@taller.com	MECANICO	\N	\N	t	2026-06-04 15:25:21.323	2026-06-04 15:25:21.323
14	Mecanico Juan	Duban@taller.com	MECANICO	\N	\N	t	2026-06-04 23:01:33.328	2026-06-04 23:01:33.328
15	Mecanico Juan	Duban123@taller.com	ADMIN	\N	\N	t	2026-06-04 23:01:56.294	2026-06-04 23:01:56.294
16	Juan Mecanico	juan@bike.com	MECANICO	\N	\N	t	2026-06-05 01:56:36.4	2026-06-05 01:56:36.4
\.


--
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.users_id_seq', 9, true);


--
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: idx_users_email; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_users_email ON public.users USING btree (email);


--
-- Name: idx_users_role; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_users_role ON public.users USING btree (role);


--
-- PostgreSQL database dump complete
--

\unrestrict cE84caykHGrLSh4cBSw3YcvfZ5WdxiKgTjhZQUAqkFJMCVTGFcVOehaqQasdB0R

