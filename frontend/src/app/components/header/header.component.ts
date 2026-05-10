import {Component, inject, OnInit} from '@angular/core';
import {AuthService} from '../../services/auth.service';
import {RouterLink, RouterLinkActive} from '@angular/router';
import {TuiDialogService, TuiIcon} from '@taiga-ui/core';
import {PolymorpheusComponent} from '@taiga-ui/polymorpheus';
import {SettingsComponent} from '../settings/settings.component';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  imports: [
    RouterLink,
    TuiIcon,
    RouterLinkActive
  ],
  styleUrls: ['./header.component.scss']
})
export class HeaderComponent implements OnInit {

  private readonly dialogs = inject(TuiDialogService);

  constructor(public authService: AuthService) { }

  ngOnInit() {}
  /*
  * Opens the settings component inside a Taiga UI dialog.
 * When the dialog returns `true`, the user has successfully updated their settings.
   */
  openSettings(): void {
    this.dialogs
      .open<boolean>(new PolymorpheusComponent(SettingsComponent), {
        label: 'Settings',
        size: 'l',
        dismissible: true,
        closable: true,
      })
      .subscribe((updated) => {
        if (updated) {
          // optional: Userdaten im Header neu laden
          // z.B. this.authService.refreshUser();
        }
      });
  }

}
