import { Injectable } from '@angular/core';
import { Router, UrlTree } from '@angular/router';

@Injectable({ providedIn: 'root' })
export class DialogUrlService {
  constructor(private router: Router) {}

  getDialogUrl(outlet: string, path: string): UrlTree {
    const baseUrl = this.router.url.replace(/\(dialog:[^)]*\)/g, '');
    return this.router.parseUrl(`${baseUrl}(${outlet}:${path})`);
  }

  getPostDialogUrl(id: string): UrlTree {
    return this.getDialogUrl('dialog', `view/${id}`);
  }
}