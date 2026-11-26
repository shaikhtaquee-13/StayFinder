import { Component, input } from '@angular/core';

import { DestinationTheme } from '../../core/destination-theme';

let nextId = 0;

/**
 * Flat, poster-style illustration of a destination, drawn in SVG so it is original,
 * scales to any size and never fails to load.
 */
@Component({
  selector: 'app-destination-art',
  templateUrl: './destination-art.html',
  styles: [
    `
      :host {
        display: block;
        width: 100%;
        height: 100%;
      }
      svg {
        display: block;
        width: 100%;
        height: 100%;
      }
    `,
  ],
})
export class DestinationArt {
  readonly theme = input.required<DestinationTheme>();
  /** 'bottom' keeps the ground visible when the illustration is cropped into a wide frame. */
  readonly anchor = input<'center' | 'bottom'>('center');
  /** Unique id prefix so SVG patterns don't clash when several illustrations are on one page. */
  protected readonly uid = `art${nextId++}`;
}
