import {
  ChangeDetectionStrategy,
  Component,
  computed,
  effect,
  ElementRef,
  OnDestroy,
  signal,
  ViewChild
} from '@angular/core';
import {FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators} from '@angular/forms';
import {TuiCardLarge, TuiForm, TuiHeader, TuiItemGroup} from '@taiga-ui/layout';
import {
  TuiFile,
  TuiFiles,
  TuiInputDateTime,
  TuiStepper,
  TuiTabs,
  TuiTooltip,
  TuiFileLike,
  TuiAvatar,
  TuiChip,
  TuiShrinkWrap,
  TuiToast,
  TuiTextarea,
  TuiInputNumber
} from '@taiga-ui/kit';
import {
  TUI_VALIDATION_ERRORS,
  TuiButton,
  TuiCalendar,
  TuiDropdown,
  TuiError,
  TuiIcon,
  TuiInput,
  TuiLabel,
  TuiNotification,
  TuiNotificationService,
  TuiNumberFormat,
  TuiTextfield,
  TuiTitle
} from '@taiga-ui/core';
import {finalize, Observable, of, startWith, switchMap} from 'rxjs';
import {TuiDay, TuiTime} from '@taiga-ui/cdk/date-time';
import { toSignal } from '@angular/core/rxjs-interop';
import { LocationAccuracy } from '../../dtos/LocationAccuracy.enum';
import { TuiPlatform } from '@taiga-ui/cdk/directives/platform';
import ExifReader from 'exifreader';

import L from 'leaflet';
import { PostService } from '../../services/post.service';
import { Router } from '@angular/router';
import { PostSummary } from '../../dtos/post';
import { AsyncPipe } from '@angular/common';
import { LoadingFullComponent } from '../../loading-full/loading-full.component';

const iconDefault = L.icon({
  iconRetinaUrl: 'assets/marker-icon-2x.png',
  iconUrl: 'assets/marker-icon.png',
  shadowUrl: 'assets/marker-shadow.png',
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
  tooltipAnchor: [16, -28],
  shadowSize: [41, 41]
});
L.Marker.prototype.options.icon = iconDefault;

@Component({
  selector: 'app-upload',
  templateUrl: './upload.component.html',
  styleUrls: ['./upload.component.scss'],
  providers: [
    {
      provide: TUI_VALIDATION_ERRORS,
      useValue: {
        maxlength: ({ requiredLength }: { requiredLength: string }) =>
          `Maximum ${requiredLength} characters allowed`,
      },
    },
  ],
  imports: [
    ReactiveFormsModule,
    FormsModule,
    TuiButton,
    TuiCalendar,
    TuiDropdown,
    TuiIcon,
    TuiInput,
    TuiLabel,
    TuiTextfield,
    TuiTitle,
    TuiFile,
    TuiFiles,
    TuiInputDateTime,
    TuiStepper,
    TuiTabs,
    TuiTooltip,
    TuiCardLarge,
    TuiForm,
    TuiHeader,
    TuiAvatar,
    TuiChip,
    TuiItemGroup,
    TuiPlatform,
    TuiShrinkWrap,
    TuiToast,
    TuiNotification,
    TuiTextarea,
    TuiError,
    TuiInputNumber,
    AsyncPipe,
    TuiNumberFormat,
    TuiInputNumber,
    LoadingFullComponent
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UploadComponent implements OnDestroy {
  @ViewChild('mapContainer') mapContainer!: ElementRef;

  protected readonly index = signal(0);
  protected readonly isLoading = signal(false);

  protected readonly form = new FormGroup({
    camera:       new FormControl('', [Validators.maxLength(255)]),
    aperture:     new FormControl<string>(''),
    shutterSpeed: new FormControl<string>(''),
    focalLength:  new FormControl<string>(''),
    iso:          new FormControl<string>(''),
    time:         new FormControl<[TuiDay, TuiTime] | null>(null),
    latitude:     new FormControl<number | null>(null),
    longitude:    new FormControl<number | null>(null),
    accuracy:     new FormControl<LocationAccuracy>(LocationAccuracy.PRECISE),
    caption:      new FormControl<string>('', [Validators.maxLength(500)]),
  });

  protected readonly fileControl = new FormControl<TuiFileLike | null>(
    null,
    Validators.required
  );

  private readonly stepFields: Record<number, string[]> = {
    0: ['camera', 'aperture', 'shutterSpeed', 'focalLength', 'iso', 'time'],
    1: ['latitude', 'longitude', 'accuracy'],
    2: ['caption'],
  };

  private map?: L.Map;
  private marker?: L.Marker;

  protected readonly accuracyOptions: LocationAccuracy[] = Object.values(LocationAccuracy);

  constructor(
    private postService: PostService,
    private router: Router,
    private notifications: TuiNotificationService
  ) {
    effect(() => {
      if (this.index() === 1) {
        setTimeout(() => this.initMap(), 100);
      } else {
        this.destroyMap();
      }
    });
  }

  protected readonly fileValue = toSignal(
    this.fileControl.valueChanges.pipe(
      startWith(this.fileControl.value),
      switchMap((file) => {
        if (file) {
          this.extractExif(file as File);
        } else {
          this.form.patchValue({
            camera: '',
            aperture: '',
            shutterSpeed: '',
            focalLength: '',
            iso: '',
            time: null,
          });
        }
        return of(file);
      })
    )
  );

  protected readonly previewUrl = computed(() => {
    const file = this.fileValue();
    return file ? URL.createObjectURL(file as File) : '';
  });

  private async extractExif(file: File): Promise<void> {
    try {
      const tags = await ExifReader.load(file, { expanded: true });

      if (!tags) return;

      const camera = [tags.exif?.['Make']?.description, tags.exif?.['Model']?.description]
        .filter(Boolean).join(' ').trim();

      const rawAperture = tags.exif?.['FNumber']?.description ?? '';
      const rawShutter = tags.exif?.['ExposureTime']?.description ?? '';
      const rawFocal = tags.exif?.['FocalLength']?.description ?? '';
      const iso = tags.exif?.['ISOSpeedRatings']?.description ?? '';

      const aperture = rawAperture.replace(/^f\//i, '');
      const shutterSpeed = rawShutter.includes('/')
        ? rawShutter.split('/')[1]
        : rawShutter;
      const focalLength = rawFocal.replace(/\s*mm$/i, '');

      const rawDate = tags.exif?.['DateTimeOriginal']?.description;
      const time: [TuiDay, TuiTime] | null = rawDate
        ? this.dateToTui(this.parseExifDate(rawDate))
        : null;

      const latitude = tags.gps?.Latitude ?? null;
      const longitude = tags.gps?.Longitude ?? null;

      this.form.patchValue({
        camera, aperture, shutterSpeed, focalLength, iso, time,
        latitude, longitude,
        accuracy: (latitude != null && longitude != null)
          ? LocationAccuracy.PRECISE
          : LocationAccuracy.HIDDEN,
      });

    } catch (e) {
      console.warn('Could not read EXIF data:', e);
    }
  }

  private parseExifDate(raw: string): Date {
    const [datePart, timePart] = raw.split(' ');
    const [year, month, day] = datePart.split(':').map(Number);
    const [hours, minutes, seconds] = timePart.split(':').map(Number);
    return new Date(year, month - 1, day, hours, minutes, seconds);
  }

  private dateToTui(date: Date): [TuiDay, TuiTime] {
    return [
      new TuiDay(date.getFullYear(), date.getMonth(), date.getDate()),
      new TuiTime(date.getHours(), date.getMinutes(), date.getSeconds()),
    ];
  }

  private initMap(): void {
    const lat = this.form.value.latitude ?? 48.19866529820715;
    const lng = this.form.value.longitude ?? 16.368457232991677;
    const hasCoords = this.form.value.latitude !== null && this.form.value.longitude !== null;

    if (this.map) {
      this.map.setView([lat, lng], hasCoords ? 13 : 3);
      return;
    }

    this.map = L.map(this.mapContainer.nativeElement).setView([lat, lng], hasCoords ? 13 : 3);

    L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap'
    }).addTo(this.map);

    this.map.on('click', (e: L.LeafletMouseEvent) => {
      this.updateLocation(e.latlng.lat, e.latlng.lng);
    });

    this.form.valueChanges.subscribe((values) => {
      const lat = values.latitude;
      const lng = values.longitude;

      if (lat != null && lng != null) {
        this.createOrUpdateMarker(lat, lng);
        this.map?.panTo([lat, lng]);
      } else {
        this.marker?.remove();
        this.marker = undefined;
        
        if (this.form.get('accuracy')?.value !== LocationAccuracy.HIDDEN) {
          this.form.get('accuracy')?.setValue(LocationAccuracy.HIDDEN, { emitEvent: false });
        }
      }
    });

  if (hasCoords) {
    this.createOrUpdateMarker(lat, lng);
  }

  this.map.invalidateSize();
}

  private updateLocation(lat: number, lng: number): void {
    this.form.patchValue({ 
      latitude: lat, 
      longitude: lng, 
      accuracy: lat !== null && lng !== null ? this.form.value.accuracy : LocationAccuracy.HIDDEN 
    },
    { emitEvent: false }
    );
    this.createOrUpdateMarker(lat, lng);
  }

  private createOrUpdateMarker(lat: number, lng: number): void {
    if (!this.map) return;
    
    if (this.marker) {
      this.marker.setLatLng([lat, lng]);
    } else if (this.map) {
      this.marker = L.marker([lat, lng], { draggable: true }).addTo(this.map);

      this.marker.on('dragend', () => {
      const position = this.marker!.getLatLng();
      this.form.patchValue({
        latitude: position.lat,
        longitude: position.lng
      }, { emitEvent: false });
    });
    }
  }

  protected getAccuracyInfo(): string {
    switch (this.form.value?.accuracy) {
      case LocationAccuracy.PRECISE:
        return 'The exact coordinates will be displayed publicly.';
      case LocationAccuracy.MODERATE:
        return 'Blurred location to city or neighborhood level for privacy.';
      case LocationAccuracy.HIDDEN:
        return 'Hidden location data completely, no data will be displayed.';
      default:
        return '';
    }
  }

  protected removeFile(): void {
    this.fileControl.setValue(null);
  }

  protected previous(): void {
    this.index.update((i) => i - 1);
  }

  protected next(): void {
    const currentStep = this.index();
    const fields = this.stepFields[currentStep];

    fields.forEach(name => this.form.get(name)?.markAsTouched());

    if (currentStep === 0) {
      this.fileControl.markAsTouched();
    }

    const groupValid = fields.every(name => this.form.get(name)?.valid);
    const fileValid = currentStep === 0 ? this.fileControl.valid : true;

    if (groupValid && fileValid) {
      this.index.update((i) => i + 1);
    }
  }

  protected cancel(): void {
    this.fileControl.setValue(null);

    this.form.reset({
      camera: '',
      aperture: '',
      shutterSpeed: '',
      focalLength: '',
      iso: '',
      time: null,
      latitude: null,
      longitude: null,
      accuracy: LocationAccuracy.PRECISE,
      caption: '',
    });

    this.index.set(0);

    this.destroyMap();
  }

  protected post(): void {
    if (this.form.valid) {
      const formData = new FormData();

      if (this.fileControl.value) {
        formData.append('image', this.fileControl.value as File);
      }

      const values = this.form.value;
      formData.append('camera', values.camera ?? '');
      formData.append('aperture', values.aperture ?? '');
      formData.append('shutterSpeed', values.shutterSpeed ?? '');
      formData.append('focalLength', values.focalLength ?? '');
      formData.append('iso', values.iso ?? '');
      formData.append('latitude', String(values.latitude ?? ''));
      formData.append('longitude', String(values.longitude ?? ''));
      formData.append('locationAccuracy', values.accuracy ?? LocationAccuracy.HIDDEN);
      formData.append('content', values.caption ?? '');

      const [tuiDay, tuiTime] = values.time ?? [null, null];
      if (tuiDay && tuiTime) {
        const formatted = `${tuiDay.getFormattedDay('yyyy/mm/dd', '-')}T${tuiTime.toString()}`;
        formData.append('imageCreatedAt', formatted);
      }

      this.isLoading.set(true);

      let observable: Observable<PostSummary> = this.postService.create(formData);
      observable
      .pipe(
        finalize(() => {
          this.isLoading.set(false);
        })
      )
      .subscribe({
        next: () => {
          this.notifications.open("Your creation has been published.", {
            label: 'Posted:',
            appearance: 'positive',
            autoClose: 3000
          }).subscribe();
          this.router.navigate(['/feed']);
        },
        error: error => {
          if (error.status === 404) {
            this.router.navigate(['/feed']);
          }
        }
      });
    }
  }

  private destroyMap(): void {
    if (this.map) {
      this.map.remove();
      this.map = undefined;
      this.marker = undefined;
    }
  }

  ngOnDestroy(): void {
    this.destroyMap()
  }
}
