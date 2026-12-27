import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FilesUiModuleService } from '../../files-ui-module.service';
import { FileKind, StoredFile } from '../../model/storedfile.model';
import { AppIcon } from '../../../../shared/components/app-icon/app-icon';
@Component({selector:'app-files-list',standalone:true,imports:[DatePipe,DecimalPipe,AppIcon],templateUrl:'./files-list.component.html',styleUrl:'./files-list.component.scss'})
export class FilesListComponent implements OnInit {
 readonly vm=inject(FilesUiModuleService);
 readonly selectedKind=signal<FileKind>('CODE');
 readonly selected=signal<File|null>(null);
 readonly dragging=signal(false);
 readonly validation=signal<string|null>(null);
 // Client-side limit; align with the server's configured upload limit.
 readonly maxBytes=100*1024*1024;
 ngOnInit(){this.vm.load();}
 setKind(value:string){if(value==='CODE'||value==='DATASET')this.selectedKind.set(value);}
 onFile(event:Event){const input=event.target as HTMLInputElement;this.choose(input.files);input.value='';}
 choose(files:FileList|null){
  if(this.vm.saving()||!files?.length)return;
  this.selected.set(null);this.validation.set(null);
  if(files.length!==1){this.validation.set('Sélectionnez une seule archive.');return;}
  const file=files[0];
  if(!file.name.toLowerCase().endsWith('.zip')){this.validation.set('Format non pris en charge : choisissez un fichier .zip.');return;}
  if(file.size===0||file.size>this.maxBytes){this.validation.set('L’archive doit être non vide et ne pas dépasser 100 Mo.');return;}
  this.selected.set(file);
 }
 drag(event:DragEvent){event.preventDefault();if(!this.vm.saving())this.dragging.set(true);}
 drop(event:DragEvent){event.preventDefault();this.dragging.set(false);this.choose(event.dataTransfer?.files||null);}
 upload(){const file=this.selected();if(!file||this.vm.saving())return;this.vm.upload(file,this.selectedKind());}
 remove(file:StoredFile){if(confirm(`Supprimer ${file.name} ?`))this.vm.delete(file);}
}
