import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';
import { mergeApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
const browserConfig = {
  providers: [
    provideBrowserGlobalErrorListeners() // Ahora solo se ejecutará en el cliente
  ]
};
bootstrapApplication(App, mergeApplicationConfig(appConfig, browserConfig))
  .catch((err) => console.error(err));