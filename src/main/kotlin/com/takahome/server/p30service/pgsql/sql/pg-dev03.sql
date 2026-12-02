-- public.fsitem definition

-- Drop table

-- DROP TABLE public.fsitem;

CREATE TABLE public.fsitem
(
    "path"   varchar(4096)                     NOT NULL,
    pathhash int8                              NOT NULL,
    mtime    int8                              NOT NULL,
    length   int8                              NOT NULL,
    chash    int8                              NOT NULL,
    pname    varchar(255)                      NOT NULL,
    "name"   varchar(255)                      NOT NULL,
    ytbid    varchar(64)                       NOT NULL,
    ext      varchar(32)                       NOT NULL,
    extlower varchar(32)                       NOT NULL,
    metauuid uuid                              NOT NULL,
    repotype bpchar(1) NOT NULL,
    ctthash  bytea NULL,
    deleted  int8 DEFAULT 0                    NOT NULL,
    id       int8 GENERATED ALWAYS AS IDENTITY NOT NULL,
    CONSTRAINT fsitem_pkey PRIMARY KEY (id),
    CONSTRAINT fsitem_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar]))),
    CONSTRAINT fsitem_unique UNIQUE (metauuid)
);
CREATE INDEX idx_fsitem_mtime_pathhash ON public.fsitem USING btree (mtime, pathhash);



-- public.fsctt definition

-- Drop table

-- DROP TABLE public.fsctt;

CREATE TABLE public.fsctt
(
    id       int8 GENERATED ALWAYS AS IDENTITY ( INCREMENT BY 1 MINVALUE 1 MAXVALUE 9223372036854775807 START 1 CACHE 1 NO CYCLE) NOT NULL,
    ctt      bytea                                                                                                                NOT NULL,
    metauuid uuid                                                                                                                 NOT NULL,
    "path"   varchar(4096)                                                                                                        NOT NULL,
    pathhash int8                                                                                                                 NOT NULL,
    mtime    int8                                                                                                                 NOT NULL,
    length   int8                                                                                                                 NOT NULL,
    chash    int8                                                                                                                 NOT NULL,
    pname    varchar(255)                                                                                                         NOT NULL,
    "name"   varchar(255)                                                                                                         NOT NULL,
    ytbid    varchar(64)                                                                                                          NOT NULL,
    ext      varchar(32)                                                                                                          NOT NULL,
    extlower varchar(32)                                                                                                          NOT NULL,
    repotype bpchar(1) NOT NULL,
    ctthash  bytea NULL,
    CONSTRAINT fscontent_pkey PRIMARY KEY (id),
    CONSTRAINT fsctt_repotype_check CHECK ((repotype = ANY (ARRAY['S'::bpchar, 'R'::bpchar])))
);
CREATE INDEX fsctt_mtime_idx ON public.fsctt USING btree (mtime);


-- public.fsctt foreign keys

ALTER TABLE public.fsctt
    ADD CONSTRAINT fk_b_metauuid_a FOREIGN KEY (metauuid) REFERENCES public.fsitem (metauuid) ON DELETE CASCADE;



-- 希望在insert数据的时候 id列无论是什么数据，都会直接忽略然后在db中自动生成
-- pgsql中应该如何设置id列主键
--     没有这种设计，或者没有那么简单。最好在insert之前将id设置为null 不在数据中出现。


