import { LatLngTuple, TileLayerOptions } from 'leaflet';

import * as L from 'leaflet';
import 'leaflet.markercluster';

export const Leaflet = L;

export type MapViewMode = 'friends' | 'foryou' | 'discover';

export const MAP_CONFIG = {
  defaultImagePath: 'https://unpkg.com/leaflet@1.9.4/dist/images/',

  initialCenter: [47.5162, 14.5501] as LatLngTuple,
  initialZoom: 4,

  tileLayerUrl: 'https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png',
  tileLayerOptions: {
    maxZoom: 19,
  } as TileLayerOptions
};
