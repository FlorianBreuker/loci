import {Component, DestroyRef, OnInit, signal} from '@angular/core';
import {
  TuiAvatar, TuiChevron, TuiDataListWrapperComponent,
  TuiInputChipComponent, TuiInputChipDirective,
  TuiInputFiles,
  TuiInputFilesDirective, TuiMultiSelect,
  TuiPassword,
  TuiStep,
  TuiStepperComponent, TuiTextarea, TuiTextareaComponent, TuiTextareaDirective
} from "@taiga-ui/kit";
import {TuiCardLarge, TuiForm, TuiHeader} from "@taiga-ui/layout";
import {
  TuiButton, TuiButtonX,
  TuiErrorComponent, TuiFilterByInputPipe,
  TuiIcon,
  TuiInputDirective,
  TuiLabel, TuiNotificationService,
  TuiTextfieldComponent, TuiTextfieldMultiComponent,
  TuiTitle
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
import {finalize} from 'rxjs/operators';
import {UserService} from "../../services/user.service";
import { LoadingFullComponent } from '../loading-full/loading-full.component';

@Component({
  selector: 'app-sign-up',
  imports: [
    TuiStepperComponent,
    TuiButton,
    TuiStep,
    TuiCardLarge,
    TuiForm,
    TuiTextfieldComponent,
    TuiInputDirective,
    TuiLabel,
    TuiTitle,
    TuiHeader,
    ReactiveFormsModule,
    TuiPassword,
    TuiIcon,
    RouterLink,
    TuiInputFilesDirective,
    TuiInputFiles,
    TuiAvatar,
    TuiErrorComponent,
    TuiTextareaDirective,
    TuiTextareaComponent,
    TuiButtonX,
    LoadingFullComponent,
    TuiChevron,
    TuiDataListWrapperComponent,
    TuiFilterByInputPipe,
    TuiInputChipComponent,
    TuiInputChipDirective,
    TuiTextfieldMultiComponent,
    TuiTextarea,
    TuiMultiSelect
  ],
  templateUrl: './sign-up.component.html',
  styleUrl: './sign-up.component.scss',
})
export class SignUpComponent implements OnInit {
  protected readonly index = signal(0);
  protected readonly isLoading = signal(false);

  constructor(private destroyRef: DestroyRef, private userService: UserService, private router: Router,
              private notifications: TuiNotificationService) {
  }

  avatarPreviewUrl: string | ArrayBuffer | null = null;

  availablePreferences: string[] = [];

  availableLocations: string[] = [];

  protected readonly signUpForm = new FormGroup({
    email: new FormControl<string>('', [
      Validators.required,
      Validators.email,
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

  protected previous(): void {
    this.index.update((index) => index - 1);
  }

  protected next(): void {
    this.index.update((index) => index + 1);
  }

  ngOnInit() {
    this.userService.getTags()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((options) => {
        this.availablePreferences = options.preferences ?? [];
        this.availableLocations = options.locations ?? [];
      });

    this.signUpForm.controls.avatar.valueChanges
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
    if (this.signUpForm.invalid) {
      this.signUpForm.markAllAsTouched();
      return;
    }

    const formData = new FormData();
    const controls = this.signUpForm.controls;

    formData.append('email', controls.email.value || '');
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

    this.isLoading.set(true);

    this.userService.signUp(formData)
      .pipe(
        finalize(() => {
          this.isLoading.set(false);
        })
      )
      .subscribe({
        next: () => {
          this.router.navigate(['/']);
          this.notifications.open("Thanks for joining Loci", {
            label: 'Sign Up',
            appearance: 'positive',
            autoClose: 5000
          }).subscribe();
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
    this.signUpForm.controls.avatar.setValue(null);
    this.signUpForm.controls.avatar.markAsTouched();
  }

  sanitizePreferences(): void {
    this.sanitizeSelection(
      this.signUpForm.controls.preferences,
      this.availablePreferences
    );
  }

  sanitizeLocations(): void {
    this.sanitizeSelection(
      this.signUpForm.controls.locations,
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

export const passwordMatchValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const password = control.get('password');
  const confirmPassword = control.get('confirmPassword');

  return password && confirmPassword && password.value !== confirmPassword.value
    ? {passwordMismatch: true}
    : null;
};
