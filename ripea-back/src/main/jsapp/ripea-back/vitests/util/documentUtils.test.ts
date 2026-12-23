import { describe, expect, it } from 'vitest';
import { admetImprimible } from '../../src/util/documentUtils';

describe('admetImprimible', () => {
    it.each(['xml', 'XML', 'xsig'])('no admet %s', (extensio) => {
        expect(admetImprimible(extensio)).toBe(false);
    });

    it.each(['pdf', 'odt', '', undefined])('admet %s', (extensio) => {
        expect(admetImprimible(extensio)).toBe(true);
    });
});
