--
-- PostgreSQL database dump
--

\restrict EueJ8NqkALKIQ316Zi79aHoNTIbTj1bhQtOabYlokOewf4QD7Efniy35pk7OPuE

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
-- Name: update_fecha_actualizacion(); Type: FUNCTION; Schema: public; Owner: duban
--

CREATE FUNCTION public.update_fecha_actualizacion() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    NEW.fecha_actualizacion = NOW();
    RETURN NEW;
END;
$$;


ALTER FUNCTION public.update_fecha_actualizacion() OWNER TO duban;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: detalleservicio; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.detalleservicio (
    id_servicio integer NOT NULL,
    id_accesorio integer NOT NULL,
    cantidad integer NOT NULL,
    precio_unitario integer NOT NULL
);


ALTER TABLE public.detalleservicio OWNER TO duban;

--
-- Name: domicilio; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.domicilio (
    id_domicilio integer NOT NULL,
    id_servicio integer,
    direccion character varying(255) NOT NULL,
    fecha_entrega timestamp without time zone,
    estado character varying(20) DEFAULT 'Pendiente'::character varying,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por integer
);


ALTER TABLE public.domicilio OWNER TO duban;

--
-- Name: domicilio_id_domicilio_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.domicilio_id_domicilio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.domicilio_id_domicilio_seq OWNER TO duban;

--
-- Name: domicilio_id_domicilio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.domicilio_id_domicilio_seq OWNED BY public.domicilio.id_domicilio;


--
-- Name: factura; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.factura (
    id_factura integer NOT NULL,
    id_servicio integer,
    fecha_emision timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    metodo_pago character varying(50) NOT NULL,
    id_promocion integer,
    total numeric(12,2) NOT NULL,
    estado character varying(20) DEFAULT 'Pagada'::character varying,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.factura OWNER TO duban;

--
-- Name: factura_id_factura_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.factura_id_factura_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.factura_id_factura_seq OWNER TO duban;

--
-- Name: factura_id_factura_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.factura_id_factura_seq OWNED BY public.factura.id_factura;


--
-- Name: reservation_accessories; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.reservation_accessories (
    id integer NOT NULL,
    reservation_id integer NOT NULL,
    accessory_name character varying(100) NOT NULL,
    quantity integer DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.reservation_accessories OWNER TO duban;

--
-- Name: reservation_accessories_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.reservation_accessories_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.reservation_accessories_id_seq OWNER TO duban;

--
-- Name: reservation_accessories_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.reservation_accessories_id_seq OWNED BY public.reservation_accessories.id;


--
-- Name: reservations; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.reservations (
    id integer NOT NULL,
    client_id integer NOT NULL,
    bike_id integer NOT NULL,
    date_from timestamp without time zone NOT NULL,
    date_to timestamp without time zone NOT NULL,
    status character varying(20) DEFAULT 'PENDIENTE'::character varying NOT NULL,
    total_price numeric(12,2),
    cancel_reason character varying(500),
    cancelled_by character varying(20),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.reservations OWNER TO duban;

--
-- Name: reservations_id_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.reservations_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.reservations_id_seq OWNER TO duban;

--
-- Name: reservations_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.reservations_id_seq OWNED BY public.reservations.id;


--
-- Name: servicio; Type: TABLE; Schema: public; Owner: duban
--

CREATE TABLE public.servicio (
    id_servicio integer NOT NULL,
    id_usuario_cliente integer NOT NULL,
    id_empleado integer NOT NULL,
    id_bicicleta integer NOT NULL,
    tipo_servicio character varying(20) NOT NULL,
    descripcion text,
    fecha_inicio timestamp without time zone NOT NULL,
    fecha_fin timestamp without time zone,
    estado character varying(20) DEFAULT 'Activo'::character varying,
    id_precio_tarifa integer NOT NULL,
    id_promocion integer,
    id_reserva integer,
    fecha_creacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por integer,
    actualizado_por integer
);


ALTER TABLE public.servicio OWNER TO duban;

--
-- Name: servicio_id_servicio_seq; Type: SEQUENCE; Schema: public; Owner: duban
--

CREATE SEQUENCE public.servicio_id_servicio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.servicio_id_servicio_seq OWNER TO duban;

--
-- Name: servicio_id_servicio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: duban
--

ALTER SEQUENCE public.servicio_id_servicio_seq OWNED BY public.servicio.id_servicio;


--
-- Name: domicilio id_domicilio; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.domicilio ALTER COLUMN id_domicilio SET DEFAULT nextval('public.domicilio_id_domicilio_seq'::regclass);


--
-- Name: factura id_factura; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.factura ALTER COLUMN id_factura SET DEFAULT nextval('public.factura_id_factura_seq'::regclass);


--
-- Name: reservation_accessories id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.reservation_accessories ALTER COLUMN id SET DEFAULT nextval('public.reservation_accessories_id_seq'::regclass);


--
-- Name: reservations id; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.reservations ALTER COLUMN id SET DEFAULT nextval('public.reservations_id_seq'::regclass);


--
-- Name: servicio id_servicio; Type: DEFAULT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.servicio ALTER COLUMN id_servicio SET DEFAULT nextval('public.servicio_id_servicio_seq'::regclass);


--
-- Data for Name: detalleservicio; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.detalleservicio (id_servicio, id_accesorio, cantidad, precio_unitario) FROM stdin;
\.


--
-- Data for Name: domicilio; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.domicilio (id_domicilio, id_servicio, direccion, fecha_entrega, estado, fecha_creacion, fecha_actualizacion, creado_por) FROM stdin;
\.


--
-- Data for Name: factura; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.factura (id_factura, id_servicio, fecha_emision, metodo_pago, id_promocion, total, estado, fecha_creacion) FROM stdin;
\.


--
-- Data for Name: reservation_accessories; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.reservation_accessories (id, reservation_id, accessory_name, quantity, created_at) FROM stdin;
1	1	casco	1	2026-06-04 17:00:28.751484
2	1	candado	1	2026-06-04 17:00:28.751484
3	2	luces	1	2026-06-04 17:00:28.751484
\.


--
-- Data for Name: reservations; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.reservations (id, client_id, bike_id, date_from, date_to, status, total_price, cancel_reason, cancelled_by, created_at, updated_at) FROM stdin;
1	1	101	2026-06-05 17:00:18.22846	2026-06-06 17:00:18.22846	CONFIRMADA	45000.00	\N	\N	2026-06-04 17:00:18.22846	2026-06-04 17:00:18.22846
2	2	102	2026-06-07 17:00:18.22846	2026-06-08 17:00:18.22846	PENDIENTE	90000.00	\N	\N	2026-06-04 17:00:18.22846	2026-06-04 17:00:18.22846
3	1	103	2026-05-30 17:00:18.22846	2026-05-31 17:00:18.22846	COMPLETADA	45000.00	\N	\N	2026-06-04 17:00:18.22846	2026-06-04 17:00:18.22846
4	3	104	2026-06-11 17:00:18.22846	2026-06-12 17:00:18.22846	CONFIRMADA	45000.00	\N	\N	2026-06-04 17:00:18.22846	2026-06-04 17:00:18.22846
\.


--
-- Data for Name: servicio; Type: TABLE DATA; Schema: public; Owner: duban
--

COPY public.servicio (id_servicio, id_usuario_cliente, id_empleado, id_bicicleta, tipo_servicio, descripcion, fecha_inicio, fecha_fin, estado, id_precio_tarifa, id_promocion, id_reserva, fecha_creacion, fecha_actualizacion, creado_por, actualizado_por) FROM stdin;
\.


--
-- Name: domicilio_id_domicilio_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.domicilio_id_domicilio_seq', 1, false);


--
-- Name: factura_id_factura_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.factura_id_factura_seq', 1, false);


--
-- Name: reservation_accessories_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.reservation_accessories_id_seq', 3, true);


--
-- Name: reservations_id_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.reservations_id_seq', 4, true);


--
-- Name: servicio_id_servicio_seq; Type: SEQUENCE SET; Schema: public; Owner: duban
--

SELECT pg_catalog.setval('public.servicio_id_servicio_seq', 1, false);


--
-- Name: detalleservicio detalleservicio_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.detalleservicio
    ADD CONSTRAINT detalleservicio_pkey PRIMARY KEY (id_servicio, id_accesorio);


--
-- Name: domicilio domicilio_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.domicilio
    ADD CONSTRAINT domicilio_pkey PRIMARY KEY (id_domicilio);


--
-- Name: factura factura_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.factura
    ADD CONSTRAINT factura_pkey PRIMARY KEY (id_factura);


--
-- Name: reservation_accessories reservation_accessories_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.reservation_accessories
    ADD CONSTRAINT reservation_accessories_pkey PRIMARY KEY (id);


--
-- Name: reservations reservations_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.reservations
    ADD CONSTRAINT reservations_pkey PRIMARY KEY (id);


--
-- Name: servicio servicio_pkey; Type: CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.servicio
    ADD CONSTRAINT servicio_pkey PRIMARY KEY (id_servicio);


--
-- Name: idx_acc_reservation; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_acc_reservation ON public.reservation_accessories USING btree (reservation_id);


--
-- Name: idx_reservations_bike; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_reservations_bike ON public.reservations USING btree (bike_id);


--
-- Name: idx_reservations_client; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_reservations_client ON public.reservations USING btree (client_id);


--
-- Name: idx_reservations_dates; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_reservations_dates ON public.reservations USING btree (date_from, date_to);


--
-- Name: idx_reservations_status; Type: INDEX; Schema: public; Owner: duban
--

CREATE INDEX idx_reservations_status ON public.reservations USING btree (status);


--
-- Name: servicio trg_actualizar_fecha_servicio; Type: TRIGGER; Schema: public; Owner: duban
--

CREATE TRIGGER trg_actualizar_fecha_servicio BEFORE UPDATE ON public.servicio FOR EACH ROW EXECUTE FUNCTION public.update_fecha_actualizacion();


--
-- Name: detalleservicio detalleservicio_id_servicio_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.detalleservicio
    ADD CONSTRAINT detalleservicio_id_servicio_fkey FOREIGN KEY (id_servicio) REFERENCES public.servicio(id_servicio) ON DELETE CASCADE;


--
-- Name: domicilio domicilio_id_servicio_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.domicilio
    ADD CONSTRAINT domicilio_id_servicio_fkey FOREIGN KEY (id_servicio) REFERENCES public.servicio(id_servicio) ON DELETE CASCADE;


--
-- Name: factura factura_id_servicio_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.factura
    ADD CONSTRAINT factura_id_servicio_fkey FOREIGN KEY (id_servicio) REFERENCES public.servicio(id_servicio) ON DELETE CASCADE;


--
-- Name: reservation_accessories reservation_accessories_reservation_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: duban
--

ALTER TABLE ONLY public.reservation_accessories
    ADD CONSTRAINT reservation_accessories_reservation_id_fkey FOREIGN KEY (reservation_id) REFERENCES public.reservations(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict EueJ8NqkALKIQ316Zi79aHoNTIbTj1bhQtOabYlokOewf4QD7Efniy35pk7OPuE

