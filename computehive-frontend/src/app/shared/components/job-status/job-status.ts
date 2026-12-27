import { Component, Input } from '@angular/core';
import { AppIcon } from '../app-icon/app-icon';
@Component({selector:'app-job-status',standalone:true,imports:[AppIcon],template:`<span class="job-status" [attr.data-status]="normalized" [attr.aria-label]="'Statut : ' + label"><app-icon [name]="icon" [size]="14"/>{{label}}</span>`})
export class JobStatusComponent {
 @Input() status = '';
 get normalized(){return this.status.toUpperCase();}
 get label(){const labels:Record<string,string>={DONE:'Terminé',COMPLETED:'Terminé',FAILED:'Échec',CANCELLED:'Annulé',CANCELED:'Annulé',RUNNING:'En cours',PENDING:'En attente',QUEUED:'En attente',REASSIGNED:'Réaffecté'};return labels[this.normalized] || this.status;}
 get icon(){const icons:Record<string,string>={DONE:'done',COMPLETED:'done',FAILED:'failed',CANCELLED:'close',CANCELED:'close',RUNNING:'running',PENDING:'clock',QUEUED:'clock',REASSIGNED:'reassigned'};return icons[this.normalized] || 'help';}
}
