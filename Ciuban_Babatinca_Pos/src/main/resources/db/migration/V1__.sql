CREATE TABLE autos
(
    kennzeichen VARCHAR(255),
    garantie    date,
    farbe       VARCHAR(255),
    vorbesitzer INTEGER NOT NULL,
    id          BIGINT  NOT NULL,
    marke       OID,
    modell      OID,
    leistung    INTEGER NOT NULL,
    sitze       INTEGER NOT NULL,
    karosserie  CHAR,
    getriebe    CHAR,
    CONSTRAINT pk_autos PRIMARY KEY (id)
);

CREATE TABLE garagen
(
    bezeichnung VARCHAR(255),
    plaetze     INTEGER NOT NULL,
    id          BIGINT  NOT NULL,
    ort         OID,
    plz         OID,
    strasse     OID,
    hausnr      OID,
    CONSTRAINT pk_garagen PRIMARY KEY (id)
);

CREATE TABLE personen
(
    vorname         VARCHAR(255),
    nachname        VARCHAR(255),
    geburtsdatum    date,
    telefonnummer   VARCHAR(255),
    email           VARCHAR(255),
    id              BIGINT NOT NULL,
    mitarbeiter_typ ENUM('W', 'A', 'P', 'S', 'M'),
    ort             OID,
    plz             OID,
    strasse         OID,
    hausnr          OID,
    typ             VARCHAR(31),
    CONSTRAINT pk_personen PRIMARY KEY (id)
);

CREATE TABLE vertraege
(
    id BIGINT NOT NULL,
    CONSTRAINT pk_vertraege PRIMARY KEY (id)
);