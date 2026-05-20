import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  computed,
  effect,
  ElementRef,
  inject,
  OnDestroy,
  OnInit,
  signal,
  ViewChild
} from '@angular/core';
import {FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators} from '@angular/forms';
import {TuiCardLarge, TuiForm, TuiHeader, TuiItemGroup} from '@taiga-ui/layout';
import {
  TuiAvatar,
  TuiChip,
  TuiFile,
  TuiFileLike,
  TuiFiles,
  TuiInputDateTime,
  TuiInputDateTimeDirective,
  TuiInputNumber,
  TuiInputNumberDirective,
  TuiStep,
  TuiStepper,
  TuiStepperComponent,
  TuiTextarea,
  TuiTextareaComponent,
  TuiTextareaDirective,
  TuiTooltip
} from '@taiga-ui/kit';
import {
  TUI_VALIDATION_ERRORS,
  TuiButton,
  TuiCalendar,
  TuiDialogContext,
  TuiDropdown,
  TuiError,
  TuiErrorComponent,
  TuiErrorDirective,
  TuiIcon,
  TuiInput,
  TuiInputDirective,
  TuiLabel,
  TuiNotification,
  TuiNotificationDirective,
  TuiNotificationService,
  TuiNumberFormat,
  TuiTextfield,
  TuiTextfieldComponent,
  TuiTextfieldOptionsDirective,
  TuiTitle
} from '@taiga-ui/core';
import {POLYMORPHEUS_CONTEXT} from "@taiga-ui/polymorpheus";
import {finalize, of, startWith, switchMap} from 'rxjs';
import {TuiDay, TuiTime} from '@taiga-ui/cdk/date-time';
import {toSignal} from '@angular/core/rxjs-interop';
import {LocationAccuracy} from '../../dtos/LocationAccuracy.enum';
import {TuiPlatform} from '@taiga-ui/cdk/directives/platform';
import ExifReader from 'exifreader';

import L from 'leaflet';
import {PostService} from '../../services/post.service';
import {Router} from '@angular/router';
import {PostDetailed, PostEdit} from '../../dtos/post';
import {AsyncPipe, NgClass} from '@angular/common';
import {LoadingFullComponent} from '../loading-full/loading-full.component';

interface EditPostDialogData {
  post: PostDetailed;
}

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
  selector: 'app-create-edit',
  templateUrl: './create-edit.component.html',
  styleUrls: ['./create-edit.component.scss'],
  providers: [
    {
      provide: TUI_VALIDATION_ERRORS,
      useValue: {
        maxlength: ({requiredLength}: { requiredLength: string }) =>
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
    TuiTooltip,
    TuiCardLarge,
    TuiForm,
    TuiHeader,
    TuiAvatar,
    TuiChip,
    TuiItemGroup,
    TuiPlatform,
    TuiNotification,
    TuiTextarea,
    TuiError,
    TuiInputNumber,
    AsyncPipe,
    TuiNumberFormat,
    LoadingFullComponent,
    TuiErrorComponent,
    TuiErrorDirective,
    TuiInputDateTimeDirective,
    TuiInputDirective,
    TuiInputNumberDirective,
    TuiNotificationDirective,
    TuiStep,
    TuiStepperComponent,
    TuiTextareaComponent,
    TuiTextareaDirective,
    TuiTextfieldComponent,
    TuiTextfieldOptionsDirective,
    NgClass
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CreateEditComponent implements OnInit, OnDestroy {
  @ViewChild('mapContainer') mapContainer!: ElementRef;

  private readonly cdr = inject(ChangeDetectorRef);

  private readonly context = inject<TuiDialogContext<boolean, EditPostDialogData> | null>(
    POLYMORPHEUS_CONTEXT,
    {optional: true}
  );

  protected readonly index = signal(0);
  protected readonly isLoading = signal(false);
  protected readonly viewMode = signal<'create' | 'edit'>('create');
  protected readonly postDetails = signal<PostDetailed | null>(null);

  protected readonly accuracyOptions: LocationAccuracy[] = Object.values(LocationAccuracy);

  protected readonly fileControl = new FormControl<TuiFileLike | null>(null);

  protected readonly form = new FormGroup({
    camera: new FormControl<string | null>('', [Validators.maxLength(255)]),
    aperture: new FormControl<number | null>(null),
    shutterSpeed: new FormControl<number | null>(null),
    focalLength: new FormControl<number | null>(null),
    iso: new FormControl<number | null>(null),
    imageCreatedAt: new FormControl<[TuiDay, TuiTime] | null>(null),
    latitude: new FormControl<number | null>(null),
    longitude: new FormControl<number | null>(null),
    accuracy: new FormControl<LocationAccuracy>(LocationAccuracy.PRECISE),
    caption: new FormControl<string | null>('', [Validators.maxLength(500)]),
  });

  private readonly stepFields: Record<number, string[]> = {
    0: ['camera', 'aperture', 'shutterSpeed', 'focalLength', 'iso', 'imageCreatedAt'],
    1: ['latitude', 'longitude', 'accuracy'],
    2: ['caption'],
  };

  private map?: L.Map;
  private marker?: L.Marker;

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

  ngOnInit(): void {
    if (this.context && this.context.data?.post) {
      this.viewMode.set('edit');
      const post = this.context.data.post;
      this.postDetails.set(post);

      let parsedTime: [TuiDay, TuiTime] | null = null;
      if (post.imageCreatedAt) {
        const date = new Date(post.imageCreatedAt);
        parsedTime = [
          TuiDay.fromLocalNativeDate(date),
          TuiTime.fromLocalNativeDate(date)
        ];
      }

      this.form.patchValue({
        camera: post.camera ?? '',
        aperture: post.aperture,
        shutterSpeed: post.shutterSpeed,
        focalLength: post.focalLength,
        iso: post.iso,
        caption: post.content ?? '',
        accuracy: post.locationAccuracy ?? LocationAccuracy.PRECISE,
        latitude: post.latitude,
        longitude: post.longitude,
        imageCreatedAt: parsedTime
      });
    } else {
      this.viewMode.set('create');
      // Set the file control to required only if we are creating a new post
      this.fileControl.setValidators([Validators.required]);
      this.fileControl.updateValueAndValidity();
    }
    this.cdr.markForCheck();
  }

  protected readonly fileValue = toSignal(
    this.fileControl.valueChanges.pipe(
      startWith(this.fileControl.value),
      switchMap((file) => {
        if (file && this.viewMode() === 'create') {
          this.extractExif(file as File);
        } else if (!file && this.viewMode() === 'create') {
          this.form.patchValue({
            camera: '',
            aperture: null,
            shutterSpeed: null,
            focalLength: null,
            iso: null,
            imageCreatedAt: null,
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
      const tags = await ExifReader.load(file, {expanded: true});
      if (!tags) return;

      const camera = [tags.exif?.['Make']?.description, tags.exif?.['Model']?.description]
        .filter(Boolean).join(' ').trim();

      const rawAperture = tags.exif?.['FNumber']?.description ?? '';
      const rawShutter = tags.exif?.['ExposureTime']?.description ?? '';
      const rawFocal = tags.exif?.['FocalLength']?.description ?? '';
      const rawIso = tags.exif?.['ISOSpeedRatings']?.description ?? '';

      const apertureStr = rawAperture.replace(/^f\//i, '');
      const shutterStr = rawShutter.includes('/') ? rawShutter.split('/')[1] : rawShutter;
      const focalStr = rawFocal.replace(/\s*mm$/i, '');

      const parsedAperture = apertureStr ? Number(apertureStr) : null;
      const parsedShutter = shutterStr ? Number(shutterStr) : null;
      const parsedFocal = focalStr ? Number(focalStr) : null;
      const parsedIso = rawIso ? Number(rawIso) : null;

      const rawDate = tags.exif?.['DateTimeOriginal']?.description;
      const imageCreatedAt: [TuiDay, TuiTime] | null = rawDate
        ? this.dateToTui(this.parseExifDate(rawDate))
        : null;

      const latitude = tags.gps?.Latitude ?? null;
      const longitude = tags.gps?.Longitude ?? null;

      this.form.patchValue({
        camera,
        aperture: Number.isNaN(parsedAperture) ? null : parsedAperture,
        shutterSpeed: Number.isNaN(parsedShutter) ? null : parsedShutter,
        focalLength: Number.isNaN(parsedFocal) ? null : parsedFocal,
        iso: Number.isNaN(parsedIso) ? null : parsedIso,
        imageCreatedAt,
        latitude,
        longitude,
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
    const hasCoords = this.form.value.latitude != null && this.form.value.longitude != null;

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
          this.form.get('accuracy')?.setValue(LocationAccuracy.HIDDEN, {emitEvent: false});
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
      {emitEvent: false}
    );
    this.createOrUpdateMarker(lat, lng);
  }

  private createOrUpdateMarker(lat: number, lng: number): void {
    if (!this.map) return;

    if (this.marker) {
      this.marker.setLatLng([lat, lng]);
    } else if (this.map) {
      this.marker = L.marker([lat, lng], {draggable: true}).addTo(this.map);

      this.marker.on('dragend', () => {
        const position = this.marker!.getLatLng();
        this.form.patchValue({
          latitude: position.lat,
          longitude: position.lng
        }, {emitEvent: false});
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

    if (currentStep === 0 && this.viewMode() === 'create') {
      this.fileControl.markAsTouched();
    }

    const groupValid = fields.every(name => this.form.get(name)?.valid);
    const fileValid = (currentStep === 0 && this.viewMode() === 'create') ? this.fileControl.valid : true;

    if (groupValid && fileValid) {
      this.index.update((i) => i + 1);
    }
  }

  protected cancel(): void {
    if (this.viewMode() === 'edit' && this.context) {
      this.context.completeWith(false);
      return;
    }

    this.fileControl.setValue(null);
    this.form.reset({
      camera: '', aperture: null, shutterSpeed: null, focalLength: null,
      iso: null, imageCreatedAt: null, latitude: null, longitude: null,
      accuracy: LocationAccuracy.PRECISE, caption: '',
    });
    this.index.set(0);
    this.destroyMap();
  }

  protected submit(): void {
    if (this.form.valid) {
      this.isLoading.set(true);
      const values = this.form.value;

      if (this.viewMode() === 'create') {
        const formData = new FormData();
        if (this.fileControl.value) {
          formData.append('image', this.fileControl.value as File);
        }

        formData.append('camera', values.camera ?? '');
        formData.append('aperture', String(values.aperture ?? ''));
        formData.append('shutterSpeed', String(values.shutterSpeed ?? ''));
        formData.append('focalLength', String(values.focalLength ?? ''));
        formData.append('iso', String(values.iso ?? ''));
        formData.append('latitude', String(values.latitude ?? ''));
        formData.append('longitude', String(values.longitude ?? ''));
        formData.append('locationAccuracy', values.accuracy ?? LocationAccuracy.HIDDEN);
        formData.append('content', values.caption ?? '');

        const [tuiDay, tuiTime] = values.imageCreatedAt ?? [null, null];
        if (tuiDay && tuiTime) {
          const formatted = `${tuiDay.getFormattedDay('yyyy/mm/dd', '-')}T${tuiTime.toString()}`;
          formData.append('imageCreatedAt', formatted);
        }

        this.postService.create(formData).pipe(
          finalize(() => this.isLoading.set(false))
        ).subscribe({
          next: () => {
            this.notifications.open("Your creation has been published.", {
              label: 'Posted:', appearance: 'positive', autoClose: 3000
            }).subscribe();
            this.router.navigate(['/feed']);
          },
          error: error => {
            if (error.status === 404) this.router.navigate(['/feed']);
          }
        });

      } else if (this.viewMode() === 'edit') {

        const post = this.postDetails();
        if (!post) return;

        const postEdit: PostEdit = {
          camera: values.camera ?? undefined,
          content: values.caption ?? undefined,
          locationAccuracy: values.accuracy ?? undefined,
          aperture: values.aperture?.toString(),
          shutterSpeed: values.shutterSpeed?.toString(),
          focalLength: values.focalLength?.toString(),
          iso: values.iso?.toString(),
          latitude: values.latitude?.toString(),
          longitude: values.longitude?.toString(),
          imageCreatedAt: values.imageCreatedAt
            ? this.convertTuiToDate(values.imageCreatedAt)
            : undefined,
        };

        this.postService.update(post.id, postEdit).pipe(
          finalize(() => this.isLoading.set(false))
        ).subscribe({
          next: () => {
            this.notifications.open("Your post has been updated.", {
              label: 'Updated:', appearance: 'positive', autoClose: 3000
            }).subscribe();
            if (this.context) this.context.completeWith(true);
          },
          error: error => {
          }
        });
      }
    }
  }

  private destroyMap(): void {
    if (this.map) {
      this.map.remove();
      this.map = undefined;
      this.marker = undefined;
    }
  }

  convertTuiToDate = ([tuiDay, tuiTime]: [TuiDay, TuiTime]): Date => {
    return new Date(
      tuiDay.year,
      tuiDay.month - 1, // Subtract 1 to match JavaScript's 0-indexed months
      tuiDay.day,
      tuiTime.hours,
      tuiTime.minutes
    );
  }

  ngOnDestroy(): void {
    this.destroyMap();
  }
}
