import {RefObject, useEffect, useRef} from "react";

/** L'element que ha de rebre el focus a partir del que porta el nom del camp. */
const controlDelCamp = (element: HTMLElement): HTMLElement | null => {
    // Desplegables: l'input amb el nom és ocult, el focus el rep el combobox
    if (element.getAttribute('aria-hidden') === 'true') {
        return element.parentElement?.querySelector<HTMLElement>('[role="combobox"]') ?? null;
    }
    // Autocomplets: el nom el porta el contenidor
    return element.matches('input, textarea') ? element : element.querySelector<HTMLElement>('input');
}

const esDesactivat = (control: HTMLElement) =>
    control.matches(':disabled') || control.getAttribute('aria-disabled') === 'true';

/**
 * Porta el focus (i l'scroll) al primer camp pendent d'informar, seguint l'ordre del formulari.
 * Només ho fa una vegada, quan les dades ja s'han carregat. Els camps desactivats no poden rebre
 * el focus: si tots ho estan, només s'hi fa scroll.
 * Els camps es passen per referència: el diàleg guarda el contingut tal com era en crear-lo, i
 * una prop normal no arribaria actualitzada al formulari.
 */
const useFocusCampPendent = (campsRef: RefObject<string[] | undefined>, carregat: boolean) => {
    const containerRef = useRef<HTMLDivElement>(null);
    const fet = useRef(false);

    useEffect(() => {
        if (fet.current || !carregat || !campsRef.current?.length) return;
        // Els camps es pinten (i el diàleg acaba d'obrir-se) un moment després de carregar les dades:
        // es reintenta fins que apareixen, sense esperar-hi indefinidament.
        let intents = 0;
        const interval = setInterval(() => {
            const selector = (campsRef.current ?? []).map(camp => `[name="${camp}"]`).join(',');
            const controls = Array.from(containerRef.current?.querySelectorAll<HTMLElement>(selector) ?? [])
                .map(controlDelCamp)
                .filter(control => control != null);
            const control = controls.find(c => !esDesactivat(c)) ?? controls[0];
            if (control) {
                control.focus({preventScroll: true});
                control.scrollIntoView?.({block: 'center'});
                fet.current = true;
            }
            if (control || ++intents >= 30) clearInterval(interval);
        }, 100);
        return () => clearInterval(interval);
    }, [campsRef, carregat]);

    return containerRef;
}
export default useFocusCampPendent;
