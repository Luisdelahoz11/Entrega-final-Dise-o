--
-- PostgreSQL database dump
--

\restrict YDQOkdl7dceGa00NXppXii5EIfSIoWUruPGmOOmRin9bWdRSTN63UpltMp5ZWjX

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
    id integer NOT NULL,
    name character varying(150) NOT NULL,
    email character varying(200) NOT NULL,
    password_hash character varying(64) NOT NULL,
    role character varying(30) DEFAULT 'CLIENTE'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT chk_role CHECK (((role)::text = ANY ((ARRAY['SUPERADMIN'::character varying, 'ADMIN'::character varying, 'CLIENTE'::character varying, 'ARRENDADOR'::character varying, 'REPARTIDOR'::character varying, 'MECANICO'::character varying, 'ALMACEN'::character varying])::text[])))
);


ALTER TABLE public.users OWNER TO duban;

--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.users_id_seq
    AS integer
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

COPY public.users (id, name, email, password_hash, role, created_at) FROM stdin;
1	Super Administrador	superadmin@bikeshare.com	4e4c56e4a15f89f05c2f4c72613da2a18c9665d4f0d6acce16415eb06f9be776	SUPERADMIN	2026-06-03 22:35:01.70436
2	Administrador Principal	admin@bikeshare.com	240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9	ADMIN	2026-06-03 22:35:01.70436
3	Carlos Pérez	carlos@mail.com	09a31a7001e261ab1e056182a71d3cf57f582ca9a29cff5eb83be0f0549730a9	CLIENTE	2026-06-03 22:35:01.70436
4	María González	maria@mail.com	09a31a7001e261ab1e056182a71d3cf57f582ca9a29cff5eb83be0f0549730a9	CLIENTE	2026-06-03 22:35:01.70436
5	Juan Arrendador	arrendador@mail.com	c34313c66ebee9f0abd767b32e9c3794369a2fa7d5e97376f9d44a0ab2b006f6	ARRENDADOR	2026-06-03 22:35:01.70436
6	Andrés Gómez	mecanico@bikeshare.com	a476a2f8ee1e5871eb2f057eb0764b733f10aa39ff4f9af318599124ab505bd6	MECANICO	2026-06-03 22:35:01.70436
7	Pedro Almacén	almacen@bikeshare.com	67ed8e80ce399188b15e9128b9777790ca6b6d1a63cb32d95a35f2a20d3ca00c	ALMACEN	2026-06-03 22:35:01.70436
8	Luis Repartidor	repartidor@bikeshare.com	455b6e367fbcbff23882cbe5c410464523ddf9e01c81ef43e98b8d37ae77e86f	REPARTIDOR	2026-06-03 22:35:01.70436
9	Andres	andres@test.com	8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92	CLIENTE	2026-06-03 23:40:44.366507
10	Administrador Prueba	adminprueba@bikeshare.com	3b612c75a7b5048a435fb6ec81e52ff92d6d795a8b5a9c17070f6a63c97a53b2	ADMIN	2026-06-04 00:10:17.400441
11	Carlos Pérez	carlos@test.com	8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92	CLIENTE	2026-06-04 02:22:03.319029
12	Admin Almacén	admin@warehouse.com	8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92	ALMACEN	2026-06-04 12:04:14.156318
13	Mecanico Juan	juan@taller.com	a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3	MECANICO	2026-06-04 15:25:21.045328
14	Mecanico Juan	Duban@taller.com	a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3	MECANICO	2026-06-04 23:01:33.104815
15	Mecanico Juan	Duban123@taller.com	a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3	ADMIN	2026-06-04 23:01:56.288304
16	Juan Mecanico	juan@bike.com	a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3	MECANICO	2026-06-05 01:56:36.14766
\.


--
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.users_id_seq', 16, true);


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

CREATE UNIQUE INDEX idx_users_email ON public.users USING btree (lower((email)::text));


--
-- Name: idx_users_role; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_users_role ON public.users USING btree (role);


--
-- PostgreSQL database dump complete
--

\unrestrict YDQOkdl7dceGa00NXppXii5EIfSIoWUruPGmOOmRin9bWdRSTN63UpltMp5ZWjX

