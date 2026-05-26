import { Component, Input, OnChanges, OnInit, SimpleChanges, computed, inject, input } from '@angular/core';
import { Router } from '@angular/router';
import { TuiBadge } from '@taiga-ui/kit';

interface TextFragment {
  text: string;
  isTag: boolean;
}

@Component({
  selector: 'app-tag-renderer',
  templateUrl: './tag-renderer.component.html',
  imports: [TuiBadge],
  styleUrl: './tag-renderer.component.scss',
})
export class TagRendererComponent {
  text = input<string>('');

  private router = inject(Router);

  fragments = computed<TextFragment[]>(() => {
    const currentText = this.text();
    if (!currentText) return [];

    const regex = /(\s[#@~][^\s]*[a-zA-Z0-9À-ÿ_]|^[#@~][^\s]*[a-zA-Z0-9À-ÿ_])/g;
    const parts = currentText.split(regex);

    return parts.map(part => {
      const trimmed = part.trim();
      const isTag = trimmed.startsWith('#') || trimmed.startsWith('@') || trimmed.startsWith('~');

      return {
        text: isTag ? trimmed : part,
        isTag
      };
    });
  });

  onChipClick(tag: string) {
    switch (tag.substring(0, 1)) {
      case '#':
        //TODO: Navigate to global search with hashtag
        break;
      case '@':
        this.safeNavigation('/profile/' + tag.substring(1));
        break;
      case '~':
        //TODO: Navigate to global search with tilde
        break;
    }
  }

  getChipAppearance(tag: string): string {
    switch (tag.substring(0, 1)) {
      case '#':
        return "neutral";
      case '@':
        return "secondary";
      case '~':
        return "info";
    }
    return "negative";
  }

  private safeNavigation(dest: string): void {
    this.router.navigate([{outlets: {dialog: null}}], {replaceUrl: true}).then(() => {
      this.router.navigateByUrl(dest);
    });
  }
}