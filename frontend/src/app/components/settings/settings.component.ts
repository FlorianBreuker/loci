import {Component, DestroyRef, OnInit, signal, inject,} from '@angular/core';
import {
  TuiAvatar,
  TuiFilter,
  TuiInputFiles,
  TuiInputFilesDirective,
  TuiPassword,
  TuiTextareaComponent,
  TuiTextareaDirective,
} from "@taiga-ui/kit";
import {TuiCardLarge, TuiForm, TuiHeader} from "@taiga-ui/layout";
import {POLYMORPHEUS_CONTEXT} from '@taiga-ui/polymorpheus';
import {
  TuiButton, TuiButtonX,
  TuiIcon,
  TuiInputDirective,
  TuiLabel, TuiNotificationService,
  TuiTextfieldComponent,
  TuiDialogContext,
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
import {Router, RouterLink} from "@angular/router";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {UserService} from "../../services/user.service";
import {AuthService} from "../../services/auth.service";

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
    TuiFilter,
    TuiTextareaDirective,
    TuiTextareaComponent,
    TuiButtonX
  ],
  templateUrl: './settings.component.html',
  styleUrl: './settings.component.scss',
})
export class SettingsComponent implements OnInit {
  protected readonly index = signal(0);
  private readonly context =
    inject<TuiDialogContext<boolean, void>>(POLYMORPHEUS_CONTEXT, {
      optional: true,
    });
  userName: string = "";
  biography: string = "";
  preferences: string[] | undefined;
  avatar: File | undefined;

  constructor(private destroyRef: DestroyRef, private userService: UserService, private router: Router,
              private notifications: TuiNotificationService, private authService: AuthService) {
  }


  avatarPreviewUrl: string | ArrayBuffer | null = null;
  //TODO make it work with backend in future instead of static
  readonly availablePreferences = [
    'StreetPhotography',
    'GoldenHour',
    'Macro',
    'Candid',
    'Texture',
    'Aviation',
    'MediumFormat',
    'Minimalist',
    'Reflection',
    'Astro',
    'Animals',
    'HighKey',
    'BlackAndWhite',
    'Documentary',
    'Cinematic',
    'BlueHour',
    'Architecture',
    'Insects',
    'StudioLight',
    'StillLife'
  ];
  readonly availableLocations = [
    'Paris',
    'Rome',
    'Berlin',
    'Amsterdam',
    'Prague',
    'Vienna',
    'Barcelona',
    'Lisbon',
    'Budapest',
    'Florence',
    'Copenhagen',
    'Stockholm',
    'Venice',
    'Edinburgh',
    'Dublin',
    'Santorini',
    'Reykjavik',
    'Munich',
    'Seville',
    'Oslo'
  ];

  protected readonly updateForm = new FormGroup({
    currentPassword: new FormControl<string>('', [
      Validators.required,
      Validators.minLength(8),
      Validators.maxLength(255)
    ]),
    password: new FormControl<string>('', [
      Validators.required,
      Validators.minLength(8),
      Validators.maxLength(255)
    ]),
    confirmPassword: new FormControl<string>('', [
      Validators.required,
      Validators.minLength(8),
      Validators.maxLength(255)
    ]),
    avatar: new FormControl<File | null>(null),
    username: new FormControl<string>('', [
      Validators.required,
      Validators.pattern(/^\S*$/),
      Validators.maxLength(255),
    ]),
    biography: new FormControl<string>('', [
      Validators.maxLength(1000)
    ]),
    preferences: new FormControl<string[]>([]),
    locations: new FormControl<string[]>([]),
  }, {validators: passwordMatchValidator});

  ngOnInit() {
    // Getting persistent data
    this.userName = this.authService.getUserName();
    //TODO implement functions
    // this.avatar = this.authService.getAvatar();
    // this.biography = this.authService.getBiography();
    // this.preferences = this.authService.getPreferences():
    this.updateForm.patchValue({
      username: this.userName,
    });


    this.updateForm.controls.avatar.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((file) => {
        if (file && file instanceof File) {
          const reader = new FileReader();
          reader.onload = (e) => {
            this.avatarPreviewUrl = e.target?.result ?? null;
          };
          reader.readAsDataURL(file as File);
        } else {
          this.avatarPreviewUrl = null;
        }
      });
  }

  onSubmit(): void {
    if (this.updateForm.invalid) {
      this.updateForm.markAllAsTouched();
      return;
    }

    const formData = new FormData();
    const controls = this.updateForm.controls;

    formData.append('password', controls.password.value || '');
    formData.append('confirmPassword', controls.confirmPassword.value || '');
    formData.append('username', controls.username.value || '');
    formData.append('biography', controls.biography.value || '');

    const preferences = controls.preferences.value || [];
    preferences.forEach(pref => formData.append("preferences", pref));

    const locations = controls.locations.value || [];
    locations.forEach(loc => formData.append("locations", loc));

    const avatarFile = controls.avatar.value;
    if (avatarFile instanceof File) {
      formData.append('avatar', avatarFile);
    }
    //TODO has to be looked over after implementing backend
    this.userService.update(formData).subscribe({
      next: () => {
        this.notifications.open("Yor data has been updated", {
          label: 'Save',
          appearance: 'positive',
          autoClose: 5000
        }).subscribe();

        this.context?.completeWith(true);
      },
      error: (err) => {
        let displayMessage = 'An unknown error occurred';

        if (err.error && typeof err.error === 'object') {
          if (Array.isArray(err.error.errors) && err.error.errors.length > 0) {
            displayMessage = err.error.errors.join(', ');
          } else if (err.error.message) {
            displayMessage = err.error.message;
          }
        } else if (typeof err.error === 'string') {
          displayMessage = err.error;
        }
        this.notifications.open(displayMessage, {
          label: 'Authentication:',
          appearance: 'negative',
          autoClose: 5000
        }).subscribe();
      }
    });
  }

  removeAvatar(): void {
    this.avatarPreviewUrl = null;
    this.updateForm.controls.avatar.setValue(null);
    this.updateForm.controls.avatar.markAsTouched();
  }
}

export const passwordMatchValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const password = control.get('password');
  const confirmPassword = control.get('confirmPassword');

  return password && confirmPassword && password.value !== confirmPassword.value
    ? {passwordMismatch: true}
    : null;
};
