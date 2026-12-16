-- RIPEA 1.0.9
-- Canvi de codi d'usuari (eina del superusuari): bloqueig dels dos codis mentre dura el canvi i historic.
-- CODI_NOU: nomes a la fila de l'usuari antic i mentre dura el canvi: codi al qual es canvia.
-- DATA_CANVI_CODI: a la fila de l'usuari antic, inici del canvi en curs (el bloqueig caduca sol);
--   a la fila de l'usuari nou, data del canvi ja fet.
-- CODI_ANTIC: a la fila de l'usuari nou, codi que tenia abans del canvi.
ALTER TABLE IPA_USUARI ADD CODI_ANTIC VARCHAR2(64 CHAR);
ALTER TABLE IPA_USUARI ADD CODI_NOU VARCHAR2(64 CHAR);
ALTER TABLE IPA_USUARI ADD DATA_CANVI_CODI TIMESTAMP(6);
CREATE INDEX IPA_USUARI_DATA_CANVI_CODI_I ON IPA_USUARI (DATA_CANVI_CODI);
CREATE INDEX IPA_USUARI_CODI_ANTIC_I ON IPA_USUARI (CODI_ANTIC);
