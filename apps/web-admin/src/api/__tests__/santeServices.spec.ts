import { describe, expect, it, vi, afterEach } from 'vitest'
import { verifierSante, composantsSurveilles, type ComposantSurveille } from '../santeServices'

/**
 * Tests du service de verification d'etat.
 *
 * `fetch` est simule : ces tests ne dependent d'aucun composant demarre et
 * restent executables sans infrastructure locale.
 */
describe('santeServices', () => {
  const composantDeTest: ComposantSurveille = {
    identifiant: 'service-test',
    libelle: 'Service de test',
    url: 'http://localhost:9999/actuator/health',
    commentaire: 'Composant fictif utilise par les tests',
  }

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('considere un composant comme disponible lorsque la reponse est correcte', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: true, status: 200 }))

    const resultat = await verifierSante(composantDeTest)

    expect(resultat.etat).toBe('disponible')
    expect(resultat.composant.identifiant).toBe('service-test')
  })

  it('considere un composant comme indisponible en cas de reponse en erreur', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, status: 503 }))

    const resultat = await verifierSante(composantDeTest)

    expect(resultat.etat).toBe('indisponible')
    expect(resultat.detail).toContain('503')
  })

  it('considere un composant comme indisponible lorsqu il est injoignable', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('Network error')))

    const resultat = await verifierSante(composantDeTest)

    expect(resultat.etat).toBe('indisponible')
    expect(resultat.detail).toBe('Injoignable')
  })

  it('surveille la gateway, les trois services metier et Keycloak', () => {
    const identifiants = composantsSurveilles.map((composant) => composant.identifiant)

    expect(identifiants).toContain('api-gateway')
    expect(identifiants).toContain('organization-service')
    expect(identifiants).toContain('farm-service')
    expect(identifiants).toContain('crm-service')
    expect(identifiants).toContain('keycloak')
  })
})
