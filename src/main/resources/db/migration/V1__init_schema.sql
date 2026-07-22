CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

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
-- Name: cron_system_config; Type: TABLE; Schema: public
--
CREATE TABLE public.cron_system_config (
                                           id uuid NOT NULL,
                                           created_at timestamp(6) without time zone,
                                           updated_at timestamp(6) without time zone,
                                           cron_expression character varying(255) NOT NULL,
                                           description character varying(500),
                                           enabled boolean NOT NULL,
                                           job_key character varying(255) NOT NULL,
                                           timezone character varying(100) NOT NULL
);

--
-- Name: daily_submits; Type: TABLE; Schema: public
--
CREATE TABLE public.daily_submits (
                                      date date NOT NULL,
                                      hours_worked numeric(4,2) NOT NULL,
                                      is_deleted boolean,
                                      created_at timestamp(6) without time zone,
                                      updated_at timestamp(6) without time zone,
                                      employee_id uuid NOT NULL,
                                      id uuid NOT NULL,
                                      project_id uuid NOT NULL,
                                      task_id uuid NOT NULL,
                                      weekly_submit_id uuid,
                                      work_type character varying(20) NOT NULL,
                                      status character varying(255),
                                      work_description character varying(255),
                                      CONSTRAINT daily_submits_status_check CHECK (((status)::text = ANY ((ARRAY['NEW'::character varying, 'PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying])::text[]))),
    CONSTRAINT daily_submits_work_type_check CHECK (((work_type)::text = ANY ((ARRAY['NORMAL'::character varying, 'OVERTIME'::character varying])::text[])))
);

--
-- Name: fines; Type: TABLE; Schema: public
--
CREATE TABLE public.fines (
                              id uuid NOT NULL,
                              created_at timestamp(6) without time zone,
                              updated_at timestamp(6) without time zone,
                              amount numeric(10,2) NOT NULL,
                              paid_at timestamp(6) without time zone,
                              reason character varying(500) NOT NULL,
                              status character varying(20),
                              employee_id uuid NOT NULL,
                              unlock_request_id uuid NOT NULL,
                              CONSTRAINT fines_status_check CHECK (((status)::text = ANY ((ARRAY['PAID'::character varying, 'UNPAID'::character varying])::text[])))
);

--
-- Name: invalidated_token; Type: TABLE; Schema: public
--
CREATE TABLE public.invalidated_token (
                                          created_at timestamp(6) without time zone,
                                          expiry_time timestamp(6) without time zone,
                                          updated_at timestamp(6) without time zone,
                                          id character varying(255) NOT NULL
);

--
-- Name: job_executions; Type: TABLE; Schema: public
--
CREATE TABLE public.job_executions (
                                       id uuid NOT NULL,
                                       created_at timestamp(6) without time zone,
                                       updated_at timestamp(6) without time zone,
                                       duration_ms bigint,
                                       end_time timestamp(6) without time zone,
                                       job_key character varying(255) NOT NULL,
                                       start_time timestamp(6) without time zone NOT NULL,
                                       status character varying(20) NOT NULL,
                                       CONSTRAINT job_executions_status_check CHECK (((status)::text = ANY ((ARRAY['RUNNING'::character varying, 'SUCCESS'::character varying, 'FAILED'::character varying, 'SKIPPED'::character varying])::text[])))
);

--
-- Name: payrolls; Type: TABLE; Schema: public
--
CREATE TABLE public.payrolls (
                                 base_salary_at_time numeric(15,2) NOT NULL,
                                 gross_salary numeric(15,2) NOT NULL,
                                 hourly_rate_at_time numeric(10,2) NOT NULL,
                                 is_deleted boolean,
                                 month integer NOT NULL,
                                 total_approved_hours numeric(6,2) NOT NULL,
                                 year integer NOT NULL,
                                 created_at timestamp(6) without time zone,
                                 paid_at timestamp(6) without time zone,
                                 updated_at timestamp(6) without time zone,
                                 employee_id uuid NOT NULL,
                                 id uuid NOT NULL,
                                 payment_status character varying(255),
                                 net_salary numeric(15,2),
                                 total_fines numeric(15,2),
                                 CONSTRAINT payrolls_payment_status_check CHECK (((payment_status)::text = ANY ((ARRAY['Unpaid'::character varying, 'Processing'::character varying, 'Paid'::character varying])::text[])))
);

--
-- Name: permissions; Type: TABLE; Schema: public
--
CREATE TABLE public.permissions (
                                    created_at timestamp(6) without time zone,
                                    updated_at timestamp(6) without time zone,
                                    id uuid NOT NULL,
                                    description character varying(255),
                                    name character varying(255) NOT NULL
);

--
-- Name: project_members; Type: TABLE; Schema: public
--
CREATE TABLE public.project_members (
                                        created_at timestamp(6) without time zone,
                                        updated_at timestamp(6) without time zone,
                                        id uuid NOT NULL,
                                        project_id uuid NOT NULL,
                                        user_id uuid NOT NULL,
                                        role_in_project character varying(255)
);

--
-- Name: projects; Type: TABLE; Schema: public
--
CREATE TABLE public.projects (
                                 end_date date,
                                 is_deleted boolean,
                                 start_date date,
                                 created_at timestamp(6) without time zone,
                                 updated_at timestamp(6) without time zone,
                                 id uuid NOT NULL,
                                 description character varying(255),
                                 project_name character varying(255) NOT NULL,
                                 status character varying(255),
                                 CONSTRAINT projects_status_check CHECK (((status)::text = ANY ((ARRAY['Planning'::character varying, 'Active'::character varying, 'Completed'::character varying, 'Suspended'::character varying])::text[])))
);

--
-- Name: role_permissions; Type: TABLE; Schema: public
--
CREATE TABLE public.role_permissions (
                                         created_at timestamp(6) without time zone,
                                         updated_at timestamp(6) without time zone,
                                         permission_id uuid NOT NULL,
                                         role_id uuid NOT NULL
);

--
-- Name: roles; Type: TABLE; Schema: public
--
CREATE TABLE public.roles (
                              created_at timestamp(6) without time zone,
                              updated_at timestamp(6) without time zone,
                              id uuid NOT NULL,
                              name character varying(255) NOT NULL
);

--
-- Name: salary_levels; Type: TABLE; Schema: public
--
CREATE TABLE public.salary_levels (
                                      base_salary numeric(15,2),
                                      hourly_rate numeric(10,2) NOT NULL,
                                      is_deleted boolean,
                                      created_at timestamp(6) without time zone,
                                      updated_at timestamp(6) without time zone,
                                      id uuid NOT NULL,
                                      description character varying(255),
                                      level_name character varying(255) NOT NULL
);

--
-- Name: tasks; Type: TABLE; Schema: public
--
CREATE TABLE public.tasks (
                              is_active boolean NOT NULL,
                              created_at timestamp(6) without time zone,
                              updated_at timestamp(6) without time zone,
                              id uuid NOT NULL,
                              task_name character varying(100) NOT NULL
);

--
-- Name: unlock_requests; Type: TABLE; Schema: public
--
CREATE TABLE public.unlock_requests (
                                        created_at timestamp(6) without time zone,
                                        expired_at timestamp(6) without time zone,
                                        opened_at timestamp(6) without time zone,
                                        updated_at timestamp(6) without time zone,
                                        approver_id uuid,
                                        employee_id uuid NOT NULL,
                                        id uuid NOT NULL,
                                        weekly_submit_id uuid NOT NULL,
                                        status character varying(20) NOT NULL,
                                        reason character varying(500) NOT NULL,
                                        reject_reason character varying(255),
                                        CONSTRAINT unlock_requests_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying, 'EXPIRED'::character varying])::text[])))
);

--
-- Name: user_role; Type: TABLE; Schema: public
--
CREATE TABLE public.user_role (
                                  role_id uuid NOT NULL,
                                  user_id uuid NOT NULL
);

--
-- Name: users; Type: TABLE; Schema: public
--
CREATE TABLE public.users (
                              is_deleted boolean,
                              created_at timestamp(6) without time zone,
                              updated_at timestamp(6) without time zone,
                              id uuid NOT NULL,
                              salary_level_id uuid,
                              email character varying(255) NOT NULL,
                              full_name character varying(255),
                              password character varying(255) NOT NULL,
                              phone character varying(255),
                              status character varying(255),
                              username character varying(255),
                              avatar character varying(255),
                              birthday date,
                              level character varying(255),
                              "position" character varying(255),
                              CONSTRAINT users_status_check CHECK (((status)::text = ANY ((ARRAY['Active'::character varying, 'Inactive'::character varying])::text[])))
);

--
-- Name: weekly_submits; Type: TABLE; Schema: public
--
CREATE TABLE public.weekly_submits (
                                       end_date date NOT NULL,
                                       is_deleted boolean,
                                       start_date date NOT NULL,
                                       total_hours numeric(5,2) NOT NULL,
                                       approved_at timestamp(6) without time zone,
                                       created_at timestamp(6) without time zone,
                                       submitted_at timestamp(6) without time zone,
                                       updated_at timestamp(6) without time zone,
                                       approved_by uuid,
                                       employee_id uuid NOT NULL,
                                       id uuid NOT NULL,
                                       pm_comment character varying(255),
                                       status character varying(255),
                                       CONSTRAINT weekly_submits_status_check CHECK (((status)::text = ANY ((ARRAY['NEW'::character varying, 'PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying])::text[])))
);

--
-- CONSTRAINTS & PRIMARY KEYS
--
ALTER TABLE ONLY public.cron_system_config ADD CONSTRAINT cron_system_config_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.daily_submits ADD CONSTRAINT daily_submits_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.fines ADD CONSTRAINT fines_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.invalidated_token ADD CONSTRAINT invalidated_token_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.job_executions ADD CONSTRAINT job_executions_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.payrolls ADD CONSTRAINT payrolls_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.permissions ADD CONSTRAINT permissions_name_key UNIQUE (name);
ALTER TABLE ONLY public.permissions ADD CONSTRAINT permissions_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.project_members ADD CONSTRAINT project_members_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.projects ADD CONSTRAINT projects_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.role_permissions ADD CONSTRAINT role_permissions_pkey PRIMARY KEY (permission_id, role_id);
ALTER TABLE ONLY public.roles ADD CONSTRAINT roles_name_key UNIQUE (name);
ALTER TABLE ONLY public.roles ADD CONSTRAINT roles_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.salary_levels ADD CONSTRAINT salary_levels_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.tasks ADD CONSTRAINT tasks_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.tasks ADD CONSTRAINT tasks_task_name_key UNIQUE (task_name);
ALTER TABLE ONLY public.cron_system_config ADD CONSTRAINT ukbuu750egpvdr17hj3ltmuhjo8 UNIQUE (job_key);
ALTER TABLE ONLY public.fines ADD CONSTRAINT ukcvm83lfoagjfti4d8yfake37o UNIQUE (unlock_request_id);
ALTER TABLE ONLY public.unlock_requests ADD CONSTRAINT unlock_requests_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.user_role ADD CONSTRAINT user_role_pkey PRIMARY KEY (role_id, user_id);
ALTER TABLE ONLY public.users ADD CONSTRAINT users_email_key UNIQUE (email);
ALTER TABLE ONLY public.users ADD CONSTRAINT users_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.weekly_submits ADD CONSTRAINT weekly_submits_pkey PRIMARY KEY (id);

--
-- FOREIGN KEYS
--
ALTER TABLE ONLY public.unlock_requests ADD CONSTRAINT fk20n01udsqlnxjy8vnhu7j4u35 FOREIGN KEY (approver_id) REFERENCES public.users(id);
ALTER TABLE ONLY public.payrolls ADD CONSTRAINT fk4hhkpsyiqwwiemoa1kmn32chg FOREIGN KEY (employee_id) REFERENCES public.users(id);
ALTER TABLE ONLY public.weekly_submits ADD CONSTRAINT fk7kan1rq2kp9vbn7eheqo6ceg9 FOREIGN KEY (approved_by) REFERENCES public.users(id);
ALTER TABLE ONLY public.users ADD CONSTRAINT fk7ywdim6bdx6s72dqwhb1ohxj8 FOREIGN KEY (salary_level_id) REFERENCES public.salary_levels(id);
ALTER TABLE ONLY public.fines ADD CONSTRAINT fkcia8wwq70dp80m5i9le8w01wf FOREIGN KEY (unlock_request_id) REFERENCES public.unlock_requests(id);
ALTER TABLE ONLY public.project_members ADD CONSTRAINT fkdki1sp2homqsdcvqm9yrix31g FOREIGN KEY (project_id) REFERENCES public.projects(id);
ALTER TABLE ONLY public.role_permissions ADD CONSTRAINT fkegdk29eiy7mdtefy5c7eirr6e FOREIGN KEY (permission_id) REFERENCES public.permissions(id);
ALTER TABLE ONLY public.weekly_submits ADD CONSTRAINT fkeyk3j95f6vfko2u8it0x5p3sa FOREIGN KEY (employee_id) REFERENCES public.users(id);
ALTER TABLE ONLY public.project_members ADD CONSTRAINT fkgul2el0qjk5lsvig3wgajwm77 FOREIGN KEY (user_id) REFERENCES public.users(id);
ALTER TABLE ONLY public.unlock_requests ADD CONSTRAINT fkhkbuh2jti8h8jgvsla52doqmr FOREIGN KEY (employee_id) REFERENCES public.users(id);
ALTER TABLE ONLY public.user_role ADD CONSTRAINT fkj345gk1bovqvfame88rcx7yyx FOREIGN KEY (user_id) REFERENCES public.users(id);
ALTER TABLE ONLY public.daily_submits ADD CONSTRAINT fkkjwjsrb87mvl5n1y8av2j87gf FOREIGN KEY (employee_id) REFERENCES public.users(id);
ALTER TABLE ONLY public.daily_submits ADD CONSTRAINT fkm0o25oq8gnlx8hn1hqxew34d7 FOREIGN KEY (weekly_submit_id) REFERENCES public.weekly_submits(id);
ALTER TABLE ONLY public.role_permissions ADD CONSTRAINT fkn5fotdgk8d1xvo8nav9uv3muc FOREIGN KEY (role_id) REFERENCES public.roles(id);
ALTER TABLE ONLY public.unlock_requests ADD CONSTRAINT fkn6s32yvw37lqjslrpnqc26f81 FOREIGN KEY (weekly_submit_id) REFERENCES public.weekly_submits(id);
ALTER TABLE ONLY public.fines ADD CONSTRAINT fkphn41p6hfmjadfifsc0oyfv06 FOREIGN KEY (employee_id) REFERENCES public.users(id);
ALTER TABLE ONLY public.daily_submits ADD CONSTRAINT fkqnas2er1mws0s46ohk323do2o FOREIGN KEY (project_id) REFERENCES public.projects(id);
ALTER TABLE ONLY public.daily_submits ADD CONSTRAINT fkrktthi8v73bqufxlyuijjajqd FOREIGN KEY (task_id) REFERENCES public.tasks(id);
ALTER TABLE ONLY public.user_role ADD CONSTRAINT fkt7e7djp752sqn6w22i6ocqy6q FOREIGN KEY (role_id) REFERENCES public.roles(id);
