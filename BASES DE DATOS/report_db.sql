--
-- PostgreSQL database dump
--

\restrict OgANT4rhtpOppKqTjoDvg0Ee4DOrJONFKnBbcHj59FwgQkzQmOrJGxOUifzCmhn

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
-- Name: report_cache; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.report_cache (
    cache_id integer NOT NULL,
    report_type character varying(80) NOT NULL,
    params_hash character varying(64) NOT NULL,
    payload text NOT NULL,
    generated_at timestamp with time zone DEFAULT now() NOT NULL,
    expires_at timestamp with time zone NOT NULL
);


ALTER TABLE public.report_cache OWNER TO duban;

--
-- Name: report_cache_cache_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.report_cache_cache_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.report_cache_cache_id_seq OWNER TO duban;

--
-- Name: report_cache_cache_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.report_cache_cache_id_seq OWNED BY public.report_cache.cache_id;


--
-- Name: report_cache cache_id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.report_cache ALTER COLUMN cache_id SET DEFAULT nextval('public.report_cache_cache_id_seq'::regclass);


--
-- Data for Name: report_cache; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.report_cache (cache_id, report_type, params_hash, payload, generated_at, expires_at) FROM stdin;
1	demanda_bicicletas	9d8b9f418bfab18cdb31b7fd11b3b6186d35488c80670f10f7530b5f3d3eccf4	{\n  "report": "demanda_bicicletas",\n  "period": {\n    "from": "2026-01-01",\n    "to": "2026-12-31"\n  },\n  "data": [\n    {\n      "id_bicicleta": 1.0,\n      "total_rentals": 1.0,\n      "total_hours": 1.3010456927777778\n    }\n  ],\n  "generated_at": "2026-06-05T08:20:42.059983868Z"\n}	2026-06-05 03:20:42.071841-05	2026-06-05 04:20:42.071841-05
\.


--
-- Name: report_cache_cache_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.report_cache_cache_id_seq', 1, true);


--
-- Name: report_cache report_cache_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.report_cache
    ADD CONSTRAINT report_cache_pkey PRIMARY KEY (cache_id);


--
-- Name: report_cache uq_report_cache; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.report_cache
    ADD CONSTRAINT uq_report_cache UNIQUE (report_type, params_hash);


--
-- Name: idx_cache_expires; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_cache_expires ON public.report_cache USING btree (expires_at);


--
-- Name: idx_cache_type; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_cache_type ON public.report_cache USING btree (report_type);


--
-- PostgreSQL database dump complete
--

\unrestrict OgANT4rhtpOppKqTjoDvg0Ee4DOrJONFKnBbcHj59FwgQkzQmOrJGxOUifzCmhn

