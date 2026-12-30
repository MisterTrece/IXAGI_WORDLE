-- Wordle - eskema bateratua (MySQL 8 / MariaDB)
-- Data izeneko denbora-zigiluak BIGINT dira: Java Date.getTime() milisegundoak.
CREATE DATABASE IF NOT EXISTS wordle
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wordle;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS ErronkaInfo;
DROP TABLE IF EXISTS JokatuInfo;
DROP TABLE IF EXISTS `data`;
DROP TABLE IF EXISTS Hitza;
DROP TABLE IF EXISTS Erabiltzaile;
DROP TABLE IF EXISTS JokuModu;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE JokuModu (
    idModua INT NOT NULL,
    Denbora DOUBLE NOT NULL DEFAULT 0,
    SaiakeraKopuruMaximoa INT NOT NULL DEFAULT 6,
    PRIMARY KEY (idModua),
    CONSTRAINT chk_jokomodu_saiakerak CHECK (SaiakeraKopuruMaximoa > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Erabiltzaile (
    Emaila VARCHAR(120) NOT NULL,
    Izena VARCHAR(60) NOT NULL,
    Abizena VARCHAR(80) NOT NULL DEFAULT '',
    KontuarenSorrera BIGINT NOT NULL,
    Admin TINYINT(1) NOT NULL DEFAULT 0,
    Aktibo TINYINT(1) NOT NULL DEFAULT 1,
    Pasahitza VARCHAR(255) NOT NULL,
    Galdera VARCHAR(255) NOT NULL,
    Erantzuna VARCHAR(255) NOT NULL,
    PRIMARY KEY (Emaila),
    UNIQUE KEY uq_erabiltzaile_izena (Izena),
    KEY idx_erabiltzaile_aktibo (Aktibo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Hiztegia: hitz bakoitza behin gordetzen da.
CREATE TABLE Hitza (
    Hitza VARCHAR(50) NOT NULL,
    HitzLuzera INT NOT NULL,
    PRIMARY KEY (Hitza),
    KEY idx_hitz_luzera (HitzLuzera),
    CONSTRAINT chk_hitz_luzera CHECK (HitzLuzera > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Egun bakoitzeko hitz bakarra. Data BIGINT epoch milisegundotan.
CREATE TABLE `data` (
    Data BIGINT NOT NULL,
    Hitza VARCHAR(50) NOT NULL,
    PRIMARY KEY (Data),
    UNIQUE KEY uq_data_hitza (Data, Hitza),
    CONSTRAINT fk_data_hitza FOREIGN KEY (Hitza) REFERENCES Hitza(Hitza)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE JokatuInfo (
    idPartida INT NOT NULL AUTO_INCREMENT,
    idModu INT NOT NULL,
    Emaila VARCHAR(120) NOT NULL,
    Data BIGINT NOT NULL,
    DataEguna DATE NOT NULL,
    Hitza VARCHAR(50) DEFAULT NULL,
    Irabazi TINYINT(1) NOT NULL DEFAULT 0,
    EgindakoSaiakeraKopuru INT NOT NULL DEFAULT 0,
    AsmatutakoHitzKopuru INT NOT NULL DEFAULT 0,
    DenboraSeg INT NOT NULL DEFAULT 0,
    -- Eguneko moduan (idModu=1), erabiltzaile bakoitzeko eguneko partida bakarra.
    EgunekoMuga DATE GENERATED ALWAYS AS
        (CASE WHEN idModu = 1 THEN DataEguna ELSE NULL END) STORED,
    PRIMARY KEY (idPartida),
    UNIQUE KEY uq_eguneko_partida (Emaila, EgunekoMuga),
    KEY idx_jokatu_email_data (Emaila, Data),
    KEY idx_jokatu_modua_data (idModu, Data),
    CONSTRAINT fk_jokatu_modua FOREIGN KEY (idModu) REFERENCES JokuModu(idModua),
    CONSTRAINT fk_jokatu_erabiltzailea FOREIGN KEY (Emaila) REFERENCES Erabiltzaile(Emaila),
    CONSTRAINT chk_jokatu_saiakerak CHECK (EgindakoSaiakeraKopuru >= 0),
    CONSTRAINT chk_jokatu_asmatutako CHECK (AsmatutakoHitzKopuru >= 0),
    CONSTRAINT chk_jokatu_denbora CHECK (DenboraSeg >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ErronkaInfo (
    id INT NOT NULL AUTO_INCREMENT,
    SortuEmaila VARCHAR(120) NOT NULL,
    HartzaileEmaila VARCHAR(120) NOT NULL,
    data BIGINT NOT NULL,
    Hitza VARCHAR(50) NOT NULL,
    Onartu TINYINT(1) NOT NULL DEFAULT 0,
    SaiakeraKopurua INT NOT NULL,
    Egoera VARCHAR(20) NOT NULL DEFAULT 'ZAIN',
    Irabazi TINYINT(1) NOT NULL DEFAULT 0,
    EgindakoSaiakerak INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_erronka_hartzailea (HartzaileEmaila, Egoera, data),
    KEY idx_erronka_sortzailea (SortuEmaila, data),
    CONSTRAINT fk_erronka_sortzailea FOREIGN KEY (SortuEmaila) REFERENCES Erabiltzaile(Emaila),
    CONSTRAINT fk_erronka_hartzailea FOREIGN KEY (HartzaileEmaila) REFERENCES Erabiltzaile(Emaila),
    CONSTRAINT chk_erronka_saiakerak CHECK (SaiakeraKopurua > 0),
    CONSTRAINT chk_erronka_egoera CHECK (Egoera IN ('ZAIN','JOKATUTA','ERREFUSATUTA','IRAUNGITA'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO JokuModu (idModua, Denbora, SaiakeraKopuruMaximoa) VALUES
    (1, 0, 6),
    (2, 300, 6),
    (3, 0, 6);

-- OHARRA: words.txt hiztegia aplikazioaren hasieran Hitza taulan kargatu behar da,
-- eta eguneko hitza `data` taulan sartu. Ez dira hitzak automatikoki asmatzen.
