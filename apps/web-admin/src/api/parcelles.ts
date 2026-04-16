/**
 * API des parcelles (farm-service, via la gateway).
 *
 * FONCTIONNALITE DE REFERENCE : c'est le modele a reproduire pour toute
 * nouvelle ressource (types = DTO du service, une fonction par endpoint,
 * `avecTenant: true` car farm-service est cloisonne par organisation).
 * Source des types : services/farm-service/.../api/FarmDtos.java
 */

import { appelerApi } from './clientHttp'

export interface Parcelle {
  readonly id: string
  readonly name: string
  readonly areaHectares: number
  readonly location: string | null
  readonly createdAt: string
}

export interface NouvelleParcelle {
  name: string
  areaHectares: number
  location?: string
}

export async function listerParcelles(): Promise<Parcelle[]> {
  return (await appelerApi<Parcelle[]>('/api/v1/plots', { avecTenant: true })).donnees
}

export async function creerParcelle(parcelle: NouvelleParcelle): Promise<Parcelle> {
  return (
    await appelerApi<Parcelle>('/api/v1/plots', {
      methode: 'POST',
      corps: parcelle,
      avecTenant: true,
    })
  ).donnees
}
