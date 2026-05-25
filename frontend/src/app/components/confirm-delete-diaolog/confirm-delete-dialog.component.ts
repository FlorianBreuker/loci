import {Component, inject} from "@angular/core";
import {TuiButton, TuiDialogContext} from '@taiga-ui/core';
import {POLYMORPHEUS_CONTEXT} from '@taiga-ui/polymorpheus';

@Component({
  selector: 'app-confirm-delete-dialog',
  standalone: true,
  imports: [
    TuiButton,
  ],
  templateUrl: './confirm-delete-dialog.component.html',
  styleUrls: ['./confirm-delete-dialog.component.scss'],
})
export class ConfirmDeleteDialogComponent{

  private readonly context =
    inject<TuiDialogContext<boolean, void>>(POLYMORPHEUS_CONTEXT);

  cancel(): void {
    this.context.completeWith(false);
  }

  confirm(): void {
    this.context.completeWith(true);
  }


}
