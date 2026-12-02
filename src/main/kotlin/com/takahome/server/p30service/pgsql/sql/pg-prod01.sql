-- public.fsitem definition

-- Drop table

-- DROP TABLE public.fsitem;

CREATE TABLE public.fsitem
(
    id       int8 GENERATED ALWAYS AS IDENTITY NOT NULL,
    metauuid uuid                              NOT NULL,
    repotype bpchar(1) NOT NULL,
    mtime    int8                              NOT NULL,
    length   int8                              NOT NULL,
    ytbid    varchar(64)                       NOT NULL,
    "path"   varchar(4096)                     NOT NULL,
    pathhash int8                              NOT NULL,
    pname    varchar(255)                      NOT NULL,
    "name"   varchar(255)                      NOT NULL,
    ext      varchar(32)                       NOT NULL,
    extlower varchar(32)                       NOT NULL,
    chash    int8                              NOT NULL,
    ctthash  bytea NULL,
    CONSTRAINT fsitem_pkey PRIMARY KEY (id),
    CONSTRAINT fsitem_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar]))),
    CONSTRAINT fsitem_unique UNIQUE (metauuid)
);
CREATE INDEX fsitem_repotype_idx ON public.fsitem USING btree (repotype);
CREATE INDEX fsitem_ytbid_idx ON public.fsitem USING btree (ytbid);
CREATE INDEX idx_fsitem_mtime_pathhash ON public.fsitem USING btree (mtime, pathhash);


-- public.fsctt definition

-- Drop table

-- DROP TABLE public.fsctt;

CREATE TABLE public.fsctt
(
    id        int8 GENERATED ALWAYS AS IDENTITY ( INCREMENT BY 1 MINVALUE 1 MAXVALUE 9223372036854775807 START 1 CACHE 1 NO CYCLE) NOT NULL,
    ctt       bytea                                                                                                                NOT NULL,
    metauuid  uuid                                                                                                                 NOT NULL,
    repotype  bpchar(1) NOT NULL,
    mtime     int8                                                                                                                 NOT NULL,
    ytbid     varchar(64)                                                                                                          NOT NULL,
    "path"    varchar(4096)                                                                                                        NOT NULL,
    pathhash  int8                                                                                                                 NOT NULL,
    length    int8                                                                                                                 NOT NULL,
    chash     int8                                                                                                                 NOT NULL,
    pname     varchar(255)                                                                                                         NOT NULL,
    "name"    varchar(255)                                                                                                         NOT NULL,
    ext       varchar(32)                                                                                                          NOT NULL,
    extlower  varchar(32)                                                                                                          NOT NULL,
    ctthash   bytea                                                                                                                NOT NULL,
    "version" int2 DEFAULT 0                                                                                                       NOT NULL,
    CONSTRAINT fscontent_pkey PRIMARY KEY (id),
    CONSTRAINT fsctt_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar])))
);
CREATE UNIQUE INDEX fsctt_metauuid_idx ON public.fsctt USING btree (metauuid);
CREATE INDEX fsctt_mtime_idx ON public.fsctt USING btree (mtime);

-- public.fsctt foreign keys

ALTER TABLE public.fsctt
    ADD CONSTRAINT fk_b_metauuid_a FOREIGN KEY (metauuid) REFERENCES public.fsitem (metauuid) ON DELETE CASCADE;