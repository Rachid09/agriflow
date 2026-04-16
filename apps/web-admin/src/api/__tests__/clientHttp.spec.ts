import { afterEach, describe, expect, it, vi } from 'vitest'
import {
  appelerApi,
  definirFournisseurDeJeton,
  definirFournisseurDeTenant,
  ErreurApi,
} from '../clientHttp'

/** Le client HTTP porte les regles transverses : jeton, tenant, erreurs Problem Details. */
describe('clientHttp', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
    definirFournisseurDeJeton(() => null)
    definirFournisseurDeTenant(() => null)
  })

  function simulerFetch(reponse: Response) {
    const fetchSimule = vi.fn<typeof fetch>().mockResolvedValue(reponse)
    vi.stubGlobal('fetch', fetchSimule)
    return fetchSimule
  }

  it('ajoute le jeton et le X-Tenant-Id quand avecTenant est demande', async () => {
    const fetchSimule = simulerFetch(new Response('[]', { status: 200 }))
    definirFournisseurDeJeton(async () => 'jeton-test')
    definirFournisseurDeTenant(() => 'org-1')

    await appelerApi('/api/v1/plots', { avecTenant: true })

    const entetes = fetchSimule.mock.calls[0]![1]!.headers as Headers
    expect(entetes.get('Authorization')).toBe('Bearer jeton-test')
    expect(entetes.get('X-Tenant-Id')).toBe('org-1')
  })

  it("n'envoie pas de X-Tenant-Id par defaut", async () => {
    const fetchSimule = simulerFetch(new Response('[]', { status: 200 }))
    definirFournisseurDeTenant(() => 'org-1')

    await appelerApi('/api/v1/memberships/me')

    expect((fetchSimule.mock.calls[0]![1]!.headers as Headers).has('X-Tenant-Id')).toBe(false)
  })

  it('refuse un appel cloisonne sans organisation selectionnee', async () => {
    simulerFetch(new Response('[]'))
    await expect(appelerApi('/api/v1/plots', { avecTenant: true })).rejects.toMatchObject({
      codeErreur: 'NO_TENANT_SELECTED',
    })
  })

  it('convertit un Problem Details en ErreurApi', async () => {
    simulerFetch(
      new Response(
        JSON.stringify({
          detail: 'Acces refuse',
          errorCode: 'TENANT_ACCESS_DENIED',
          correlationId: 'c-1',
        }),
        { status: 403 },
      ),
    )
    const erreur = await appelerApi('/api/v1/plots').catch((e: unknown) => e)
    expect(erreur).toBeInstanceOf(ErreurApi)
    expect(erreur).toMatchObject({
      statut: 403,
      codeErreur: 'TENANT_ACCESS_DENIED',
      correlationId: 'c-1',
    })
  })
})
