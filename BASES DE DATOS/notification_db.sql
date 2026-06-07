--
-- PostgreSQL database dump
--

\restrict Rbu2gtVxliL6R8vZ0h3pLoWpthrv599lCL6j9OE5fI6HOg0pYfbItagYDED8uBj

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
-- Name: alerts; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.alerts (
    id integer NOT NULL,
    title character varying(255) NOT NULL,
    message text,
    type character varying(50) NOT NULL,
    status character varying(50) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.alerts OWNER TO duban;

--
-- Name: alerts_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.alerts_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.alerts_id_seq OWNER TO duban;

--
-- Name: alerts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.alerts_id_seq OWNED BY public.alerts.id;


--
-- Name: notifications; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.notifications (
    id integer NOT NULL,
    event character varying(255) NOT NULL,
    recipient character varying(255) NOT NULL,
    channel character varying(50) NOT NULL,
    message text,
    status character varying(50) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.notifications OWNER TO duban;

--
-- Name: notifications_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.notifications_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.notifications_id_seq OWNER TO duban;

--
-- Name: notifications_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.notifications_id_seq OWNED BY public.notifications.id;


--
-- Name: alerts id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.alerts ALTER COLUMN id SET DEFAULT nextval('public.alerts_id_seq'::regclass);


--
-- Name: notifications id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.notifications ALTER COLUMN id SET DEFAULT nextval('public.notifications_id_seq'::regclass);


--
-- Data for Name: alerts; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.alerts (id, title, message, type, status, created_at) FROM stdin;
2	Alerta de prueba	Contenido de la alerta	STOCK	ACTIVE	2026-06-04 21:59:05.778144
3	Alerta de prueba	Contenido de la alerta	STOCK	ACTIVE	2026-06-04 22:01:53.601745
1	Alerta de prueba	Contenido de la alerta	STOCK	RESOLVED	2026-06-04 21:56:51.604175
\.


--
-- Data for Name: notifications; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.notifications (id, event, recipient, channel, message, status, created_at) FROM stdin;
1	test	tu@correo.com	EMAIL	Mensaje de prueba	SENT	2026-06-04 21:59:43.122682
\.


--
-- Name: alerts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.alerts_id_seq', 3, true);


--
-- Name: notifications_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.notifications_id_seq', 1, true);


--
-- Name: alerts alerts_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.alerts
    ADD CONSTRAINT alerts_pkey PRIMARY KEY (id);


--
-- Name: notifications notifications_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT notifications_pkey PRIMARY KEY (id);


--
-- PostgreSQL database dump complete
--

\unrestrict Rbu2gtVxliL6R8vZ0h3pLoWpthrv599lCL6j9OE5fI6HOg0pYfbItagYDED8uBj

