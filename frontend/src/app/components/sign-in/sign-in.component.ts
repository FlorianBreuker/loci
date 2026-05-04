import {Component, inject, signal} from '@angular/core';
import {FormControl, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {Router} from '@angular/router';
import {AuthService} from '../../services/auth.service';
import {AuthRequest} from '../../dtos/auth-request';
import {TuiCardLarge, TuiForm, TuiHeader} from "@taiga-ui/layout";
import {TuiPassword} from '@taiga-ui/kit';
import {
  TuiButton,
  TuiErrorComponent,
  TuiErrorDirective,
  TuiIcon,
  TuiInputDirective,
  TuiLabel,
  TuiNotificationService,
  TuiTextfieldComponent,
  TuiTitle
} from "@taiga-ui/core";

@Component({
  selector: 'app-sign-in',
  templateUrl: './sign-in.component.html',
  styleUrls: ['./sign-in.component.scss'],
  imports: [
    TuiCardLarge,
    TuiForm,
    TuiTextfieldComponent,
    TuiErrorDirective,
    TuiErrorComponent,
    TuiLabel,
    TuiInputDirective,
    TuiButton,
    ReactiveFormsModule,
    TuiIcon,
    TuiPassword,
    TuiHeader,
    TuiTitle
  ]
})
export class SignInComponent {
  submitted = false;
  error = signal(false);

  readonly signInForm = new FormGroup({
    email: new FormControl('', [Validators.required, Validators.email]),
    password: new FormControl('', [Validators.required, Validators.minLength(8)]),
  });

  constructor(
    private authService: AuthService,
    private router: Router,
    private notifications: TuiNotificationService
  ) {
  }

  signInUser(): void {
    this.submitted = true;
    this.error.set(false);

    if (this.signInForm.invalid) {
      return;
    }

    const {email, password} = this.signInForm.value;
    const authRequest = new AuthRequest(email!, password!);

    console.log('Attempting sign-in for:', email);

    this.authService.loginUser(authRequest).subscribe({
      next: () => {
        this.router.navigate(['/']);
      },
      error: (err) => {
        const message = typeof err.error === 'object' ? err.error.error : err.error;

        this.notifications.open(message, {
          label: 'Authentication:',
          appearance: 'negative',
          autoClose: 5000
        }).subscribe();
      }
    });
  }
}
