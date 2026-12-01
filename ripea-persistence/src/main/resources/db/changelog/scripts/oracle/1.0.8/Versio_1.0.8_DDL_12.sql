-- RIPEA 1.0.8
-- Índexs sobre claus foranes que fan servir els llistats i el detall d'expedient, i sobre l'estat de les anotacions.
--   IPA_DOCENVINT_DOCENV_FK_I: interessats de cada notificació (pestanya Remeses; es consulta una vegada per notificació).
--       La taula IPA_DOCUMENT_ENVIAMENT_INTER no tenia cap índex: cada consulta la recorria sencera.
--   IPA_EXPPET_ESTAT_I: llistat d'anotacions, que per defecte filtra les pendents.
--   IPA_EXPCOMMENT_EXPEDIENT_FK_I: nombre de comentaris de cada expedient (llistat d'expedients i detall).
--   IPA_EXPPET_EXPEDIENT_FK_I: anotacions d'un expedient (comptadors del detall i pestanya Anotacions).
-- Mentre es crea cada índex, les escriptures a la taula esperen: si s'executa amb l'aplicació
-- en marxa, millor fer-ho en hores de poca activitat.

CREATE INDEX IPA_DOCENVINT_DOCENV_FK_I ON IPA_DOCUMENT_ENVIAMENT_INTER (DOCUMENT_ENVIAMENT_ID);
CREATE INDEX IPA_EXPPET_ESTAT_I ON IPA_EXPEDIENT_PETICIO (ESTAT);
CREATE INDEX IPA_EXPCOMMENT_EXPEDIENT_FK_I ON IPA_EXP_COMMENT (EXPEDIENT_ID);
CREATE INDEX IPA_EXPPET_EXPEDIENT_FK_I ON IPA_EXPEDIENT_PETICIO (EXPEDIENT_ID);
