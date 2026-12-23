/**
 * Formats dels quals ConCSV no sap generar la versió imprimible (respon un error 500).
 * Ha d'estar sincronitzat amb DocumentDto.isFormatImprimible del backend.
 */
const EXTENSIONS_SENSE_IMPRIMIBLE = ['xml', 'xsig'];

/** Indica si es pot generar la versió imprimible d'un fitxer amb aquesta extensió. */
export const admetImprimible = (extensio?: string): boolean =>
    !EXTENSIONS_SENSE_IMPRIMIBLE.includes(extensio?.toLowerCase() ?? '');
