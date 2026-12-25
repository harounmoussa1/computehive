import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthUiModuleService } from '../../auth-ui-module.service';
@Component({ selector:'app-register',standalone:true,imports:[ReactiveFormsModule,RouterLink],templateUrl:'./register.component.html' })
export class RegisterComponent {
 private fb=inject(FormBuilder); private router=inject(Router); readonly auth=inject(AuthUiModuleService); errorMessage='';
 readonly form=this.fb.nonNullable.group({name:['',[Validators.required,Validators.minLength(2)]],email:['',[Validators.required,Validators.email]],password:['',[Validators.required,Validators.minLength(8)]]});
 submit(){this.errorMessage='';if(this.form.invalid){this.form.markAllAsTouched();return;}this.auth.register(this.form.getRawValue()).subscribe({next:()=>void this.router.navigate(['/auth/login'],{queryParams:{registered:'true'}}),error:e=>this.errorMessage=e.error?.error||e.error?.detail||'Inscription impossible.'});}
}
