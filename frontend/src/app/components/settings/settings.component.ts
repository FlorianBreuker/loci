import {Component, DestroyRef, OnInit, inject, ChangeDetectorRef} from '@angular/core';
import {
  TuiAvatar,
  TuiChevron,
  TuiDataListWrapper,
  TuiInputChip,
  TuiInputFiles,
  TuiInputFilesDirective,
  TuiPassword,
  TuiTextareaComponent,
  TuiTextareaDirective,
} from "@taiga-ui/kit";
import {TuiCardLarge, TuiForm, TuiHeader} from "@taiga-ui/layout";
import {POLYMORPHEUS_CONTEXT, PolymorpheusComponent} from '@taiga-ui/polymorpheus';
import {
  TuiButton,
  TuiButtonX,
  TuiDialogContext,
  TuiDialogService,
  TuiFilterByInputPipe,
  TuiIcon,
  TuiInputDirective,
  TuiLabel,
  TuiNotificationService,
  TuiTextfieldComponent,
} from "@taiga-ui/core";
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators
} from "@angular/forms";
import {UserProfileDto} from '../../dtos/user-profile';
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {UserService} from "../../services/user.service";
import {AuthService} from "../../services/auth.service";
import {Router} from "@angular/router";
import {ConfirmDeleteDialogComponent} from "../confirm-delete-diaolog/confirm-delete-dialog.component";

interface SettingsDialogData {
  profile: UserProfileDto;
}

@Component({
  selector: 'app-settings',
  imports: [
    TuiButton,
    TuiCardLarge,
    TuiForm,
    TuiTextfieldComponent,
    TuiInputDirective,
    TuiLabel,
    TuiHeader,
    ReactiveFormsModule,
    TuiPassword,
    TuiIcon,
    TuiInputFilesDirective,
    TuiInputFiles,
    TuiAvatar,
    TuiTextareaDirective,
    TuiTextareaComponent,
    TuiButtonX,

    TuiChevron,
    TuiInputChip,
    TuiDataListWrapper,
    TuiFilterByInputPipe,
  ],
  templateUrl: './settings.component.html',
  styleUrl: './settings.component.scss',
  standalone: true
})
export class SettingsComponent implements OnInit {
  private readonly context =
    inject<TuiDialogContext<boolean, SettingsDialogData> | null>(
      POLYMORPHEUS_CONTEXT,
      {optional: true}
    );
  userName: string = "";
  readonly profile: UserProfileDto;


  constructor(private destroyRef: DestroyRef, private userService: UserService,
              private notifications: TuiNotificationService, private authService: AuthService,
              private dialogs: TuiDialogService, private router: Router, private cdr: ChangeDetectorRef) {
    if (!this.context) {
      throw new Error('SettingsComponent must be opened inside a dialog.');
    }

    const profile = this.context.data?.profile;

    if (!profile) {
      throw new Error('SettingsComponent requires profile data.');
    }

    this.profile = profile;
  }


  avatarPreviewUrl: string | ArrayBuffer | null = null;

  availablePreferences: string[] = [];
  availableLocations: string[] = [];

  protected readonly profileForm = new FormGroup({
    avatar: new FormControl<File | null>(null),
    displayName: new FormControl<string>('', [
      Validators.maxLength(255),
    ]),
    biography: new FormControl<string>('', [
      Validators.maxLength(1000)
    ]),
    preferences: new FormControl<string[]>([]),
    locations: new FormControl<string[]>([]),
  });

  protected readonly passwordForm = new FormGroup({
    currentPassword: new FormControl<string>('', [
      Validators.minLength(8),
      Validators.maxLength(255)
    ]),
    newPassword: new FormControl<string>('', [
      Validators.minLength(8),
      Validators.maxLength(255)
    ]),
    confirmNewPassword: new FormControl<string>('', [
      Validators.minLength(8),
      Validators.maxLength(255)
    ])
  }, {validators: passwordUpdateValidator});

  ngOnInit() {
    // Getting tags from backend
    this.userService.getTags()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((options) => {
        this.availablePreferences = options.preferences ?? [];
        this.availableLocations = options.locations ?? [];
      });

    // Getting persistent data
    this.userName = this.authService.getUserName();
    this.profileForm.patchValue({
      displayName: this.profile.displayName ?? '',
      biography: this.profile.biography ?? '',
    });
    this.userService.getPreferencesLocations()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((preferencesLocations) => {
        this.profileForm.patchValue({
          preferences: this.mapPersistedWithItems(
            preferencesLocations.preferences ?? [],
            this.availablePreferences
          ),
          locations: this.mapPersistedWithItems(
            preferencesLocations.locations ?? [],
            this.availableLocations
          )
        });
      });

    this.profileForm.controls.avatar.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((file) => {
        if (file && file instanceof File) {
          const reader = new FileReader();
          reader.onload = (e) => {
            this.avatarPreviewUrl = e.target?.result ?? null;
            this.cdr.markForCheck();
          };
          reader.readAsDataURL(file as File);
        } else {
          this.avatarPreviewUrl = null;
          this.cdr.markForCheck();
        }
      });
  }

  saveProfile(): void {
    this.sanitizePreferences();
    this.sanitizeLocations();

    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }

    const formData = new FormData();
    const controls = this.profileForm.controls;

    formData.append('displayName', controls.displayName.value || '');
    formData.append('biography', controls.biography.value || '');

    const preferences = controls.preferences.value || [];
    preferences.forEach(pref => formData.append("preferences", pref));

    const locations = controls.locations.value || [];
    locations.forEach(loc => formData.append("locations", loc));

    const avatarFile = controls.avatar.value;
    if (avatarFile instanceof File) {
      formData.append('avatar', avatarFile);
    }

    this.userService.updateInfo(formData).subscribe({
      next: () => {
        this.showSuccessNotification('Your profile has been updated');
        this.context?.completeWith(true);
      },
      error: (err: any) => {
        this.showErrorNotification(err);
      }
    });
  }

  changePassword(): void {
    const wantsToChangePassword = !!this.passwordForm.controls.currentPassword.value?.trim();
    if (!wantsToChangePassword) {
      return;
    }

    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    const passwordDto = {
      currentPassword: this.passwordForm.controls.currentPassword.value || '',
      newPassword: this.passwordForm.controls.newPassword.value || '',
    };

    this.userService.changePassword(passwordDto).subscribe({
      next: () => {
        this.showSuccessNotification('Your password has been changed');

        this.passwordForm.reset({
          currentPassword: '',
          newPassword: '',
          confirmNewPassword: ''
        });

        this.context?.completeWith(true);
      },
      error: (err: any) => {
        this.showErrorNotification(err);
      }
    });
  }

  deleteProfile(): void {
    console.log('Delete button clicked');

    this.dialogs
      .open<boolean>(
        new PolymorpheusComponent(ConfirmDeleteDialogComponent),
        {
          label: 'Confirm deletion',
          dismissible: true,
        }
      )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        console.log('Delete user initiated');
        this.userService.deleteUser().subscribe({
          next: () => {
            this.showSuccessNotification('Your profile has been deleted successfully');

            this.authService.logoutUser();
            this.router.navigate(['/signin']);
          },
          error: err => {
            this.showErrorNotification(err);
          }
        });
      });
  }


  removeAvatar(): void {
    this.avatarPreviewUrl = null;
    this.profileForm.controls.avatar.setValue(null);
    this.profileForm.controls.avatar.markAsTouched();
    this.cdr.markForCheck();
  }

  private showSuccessNotification(message: string): void {
    this.notifications.open(message, {
      label: 'Save',
      appearance: 'positive',
      autoClose: 5000
    }).subscribe();
  }

  private showErrorNotification(err: any): void {
    this.notifications.open(this.extractErrorMessage(err), {
      label: 'Settings:',
      appearance: 'negative',
      autoClose: 5000
    }).subscribe();
  }

  private extractErrorMessage(err: any): string {
    if (err?.error && typeof err.error === 'object') {
      if (Array.isArray(err.error.errors) && err.error.errors.length > 0) {
        return err.error.errors.join(', ');
      }
      if (err.error.message) {
        return err.error.message;
      }
    }
    if (typeof err?.error === 'string') {
      return err.error;
    }
    return 'An unknown error occurred';
  }

  private mapPersistedWithItems(values: string[], availableItems: readonly string[]): string[] {
    const itemByNormalizedValue = new Map(
      availableItems.map(item => [item.trim().toLowerCase(), item])
    );

    return values.map(value => itemByNormalizedValue.get(value.trim().toLowerCase()) ?? value);
  }

  sanitizePreferences(): void {
    this.sanitizeSelection(
      this.profileForm.controls.preferences,
      this.availablePreferences
    );
  }

  sanitizeLocations(): void {
    this.sanitizeSelection(
      this.profileForm.controls.locations,
      this.availableLocations
    );
  }

  private sanitizeSelection(
    control: FormControl<string[] | null>,
    allowedItems: readonly string[]
  ): void {
    const currentValue = control.value ?? [];

    const sanitizedValue = currentValue.filter((item) =>
      allowedItems.includes(item)
    );

    if (sanitizedValue.length !== currentValue.length) {
      control.setValue(sanitizedValue);
    }
  }

}

export const passwordUpdateValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const currentPassword = control.get('currentPassword')?.value?.trim();
  const newPassword = control.get('newPassword');
  const confirmNewPassword = control.get('confirmNewPassword');

  if (!currentPassword) {
    return null;
  }

  if (!newPassword || !confirmNewPassword) {
    return {passwordRequired: true};
  }

  if (newPassword.value !== confirmNewPassword.value) {
    return {passwordMismatch: true};
  }

  return null;
};


