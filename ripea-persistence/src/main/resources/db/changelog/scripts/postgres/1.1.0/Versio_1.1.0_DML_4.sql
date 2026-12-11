-- RIPEA 1.1.0
-- Retenció d'excepcions: només es fa servir la propietat de la 1.0.8 es.caib.ripea.segonpla.monitor.excepcions.dies.
-- Versio_1.1.0_DML_1 crea es.caib.ripea.excepcions.retencio.dies, que no llegeix cap codi: s'esborra.
-- (No es modifica DML_1 per no canviar el checksum del changeset als entorns on ja s'ha executat.)
DELETE FROM IPA_CONFIG WHERE KEY = 'es.caib.ripea.excepcions.retencio.dies';
