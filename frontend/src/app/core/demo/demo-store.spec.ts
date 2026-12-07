import { DemoError, DemoStore } from './demo-store';

describe('DemoStore', () => {
  let store: DemoStore;

  beforeEach(() => (store = new DemoStore()));

  function expectError(status: DemoError['status'], action: () => unknown): void {
    try {
      action();
      fail(`une erreur ${status} était attendue`);
    } catch (error) {
      expect(error).toBeInstanceOf(DemoError);
      expect((error as DemoError).status).toBe(status);
    }
  }

  it('un décollage sort l’avion de son hangar et libère une place', () => {
    const vol = store.listVols('PREVU', 0, 10).content.find((v) => v.avionImmatriculation === 'F-GKXA')!;

    store.changeStatut(vol.id, 'EN_VOL');

    expect(store.listAvions().find((a) => a.immatriculation === 'F-GKXA')).toEqual(
      jasmine.objectContaining({ etat: 'EN_VOL', hangarId: null }),
    );
    expect(store.avionsIn('H1').length).toBe(1);
  });

  it('un vol terminé rend ses pistes', () => {
    const enVol = store.listVols('EN_VOL', 0, 10).content[0];
    expect(enVol.pisteAtterrissageId).toBe('27R');

    store.changeStatut(enVol.id, 'TERMINE');

    expect(store.listPistes('LIBRE').map((p) => p.identifier)).toContain('27R');
  });

  it('refuse les transitions interdites et les pistes occupées', () => {
    const termine = store.listVols('TERMINE', 0, 10).content[0];
    expectError(409, () => store.changeStatut(termine.id, 'PREVU'));

    const prevu = store.listVols('PREVU', 0, 10).content.find((v) => !v.pisteDecollageId)!;
    expectError(409, () => store.assignPiste(prevu.id, 'decollage', '09L'));
  });

  it('remplit un hangar jusqu’à PLEIN puis refuse le suivant', () => {
    store.createAvion({ immatriculation: 'f-test', type: 'A220', capacite: 120 });
    store.parkIn('F-TEST', 'H1');

    expect(store.listHangars('PLEIN').map((h) => h.identifier)).toEqual(['H1']);
    expectError(409, () => store.parkIn('F-HBNC', 'H1'));
  });

  it('pagine la liste des vols', () => {
    const page = store.listVols(null, 1, 2);
    expect(page.content.length).toBe(2);
    expect(page.totalElements).toBe(5);
  });

  it('trouve les pistes libres en tenant compte de la marge de 15 minutes', () => {
    const libres = store.availablePistes('2030-01-01T10:00:00', '2030-01-01T11:00:00');
    expect(libres).toEqual(['14']);
  });
});
