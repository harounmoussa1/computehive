import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { AuthUiModuleService } from '../../auth-ui-module.service';
@Component({ selector:'app-login',standalone:true,imports:[ReactiveFormsModule,RouterLink],templateUrl:'./login.component.html' })
export class LoginComponent {
 private fb=inject(FormBuilder); private router=inject(Router); private route=inject(ActivatedRoute); readonly auth=inject(AuthUiModuleService);
 errorMessage=''; infoMessage=''; showPassword=false;
 readonly form=this.fb.nonNullable.group({email:['',[Validators.required,Validators.email]],password:['',[Validators.required]]});
 constructor(){if(this.route.snapshot.queryParamMap.get('registered'))this.infoMessage='Inscription reçue. Votre compte doit être approuvé avant la première connexion.';}
 submit(){this.errorMessage='';if(this.form.invalid){this.form.markAllAsTouched();return;}this.auth.login(this.form.getRawValue()).subscribe({next:()=>void this.router.navigate(['/dashboard']),error:e=>{this.errorMessage=e.status===401?'Identifiants incorrects ou compte non actif.':e.status===429?'Trop de tentatives. Réessayez plus tard.':e.status===0?'Backend inaccessible. Vérifiez Docker et le proxy.':e.error?.error||e.error?.detail||'Connexion impossible.';}});}
}
