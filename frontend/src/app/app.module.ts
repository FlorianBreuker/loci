import {BrowserModule} from '@angular/platform-browser';
import {NgModule, provideZoneChangeDetection} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {provideHttpClient, withInterceptors, withInterceptorsFromDi} from '@angular/common/http';
import {AppRoutingModule} from './app-routing.module';
import {AppComponent} from './app.component';
import {HomeComponent} from './components/home/home.component';
import {MessageComponent} from './components/message/message.component';
import {NgbModule} from '@ng-bootstrap/ng-bootstrap';
import {httpInterceptorProviders} from './interceptors';
import {
  provideTaiga, TuiButton,
  TuiErrorComponent,
  TuiInputDirective,
  TuiLabel, TuiNotificationDirective,
  TuiRoot,
  TuiTextfieldComponent, TuiTitle
} from "@taiga-ui/core";
import {TuiCardLarge, TuiForm, TuiHeader} from "@taiga-ui/layout";
import {provideAnimationsAsync} from "@angular/platform-browser/animations/async";
import {HeaderComponent} from "./components/header/header.component";
import { errorInterceptor } from './interceptors/error.interceptor';

@NgModule({
  declarations: [
    AppComponent,
    HomeComponent,
    MessageComponent,
  ],
  bootstrap: [AppComponent],
  imports: [BrowserModule,
    AppRoutingModule,
    ReactiveFormsModule,
    NgbModule,
    FormsModule, TuiRoot, TuiTextfieldComponent, TuiErrorComponent, TuiLabel, TuiInputDirective, TuiButton, TuiNotificationDirective, TuiHeader, TuiTitle, TuiCardLarge, TuiForm,
    HeaderComponent
  ],
  providers: [
    httpInterceptorProviders,
    provideHttpClient(
      withInterceptorsFromDi(), 
      withInterceptors([errorInterceptor])
    ),
    provideZoneChangeDetection(),
    provideAnimationsAsync(),
    provideTaiga()
  ]
})
export class AppModule {
}
