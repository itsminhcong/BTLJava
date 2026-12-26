import '@vaadin/polymer-legacy-adapter/style-modules.js';
import '@vaadin/text-field/src/vaadin-text-field.js';
import '@vaadin/password-field/src/vaadin-password-field.js';
import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/tooltip/src/vaadin-tooltip.js';
import '@vaadin/button/src/vaadin-button.js';
import 'Frontend/generated/jar-resources/buttonFunctions.js';
import '@vaadin/side-nav/src/vaadin-side-nav.js';
import '@vaadin/app-layout/src/vaadin-app-layout.js';
import '@vaadin/side-nav/src/vaadin-side-nav-item.js';
import '@vaadin/horizontal-layout/src/vaadin-horizontal-layout.js';
import '@vaadin/notification/src/vaadin-notification.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/comboBoxConnector.js';
import '@vaadin/radio-group/src/vaadin-radio-group.js';
import '@vaadin/list-box/src/vaadin-list-box.js';
import '@vaadin/radio-group/src/vaadin-radio-button.js';
import '@vaadin/tabs/src/vaadin-tab.js';
import '@vaadin/checkbox-group/src/vaadin-checkbox-group.js';
import '@vaadin/grid/src/vaadin-grid-column-group.js';
import '@vaadin/grid/src/vaadin-grid.js';
import '@vaadin/grid/src/vaadin-grid-column.js';
import '@vaadin/grid/src/vaadin-grid-sorter.js';
import '@vaadin/checkbox/src/vaadin-checkbox.js';
import 'Frontend/generated/jar-resources/gridConnector.ts';
import '@vaadin/time-picker/src/vaadin-time-picker.js';
import 'Frontend/generated/jar-resources/vaadin-time-picker/timepickerConnector.js';
import 'Frontend/generated/jar-resources/vaadin-grid-flow-selection-column.js';
import '@vaadin/virtual-list/src/vaadin-virtual-list.js';
import 'Frontend/generated/jar-resources/virtualListConnector.js';
import '@vaadin/item/src/vaadin-item.js';
import 'Frontend/generated/jar-resources/menubarConnector.js';
import '@vaadin/menu-bar/src/vaadin-menu-bar.js';
import '@vaadin/dialog/src/vaadin-dialog.js';
import '@vaadin/confirm-dialog/src/vaadin-confirm-dialog.js';
import '@vaadin/integer-field/src/vaadin-integer-field.js';
import '@vaadin/email-field/src/vaadin-email-field.js';
import '@vaadin/context-menu/src/vaadin-context-menu.js';
import 'Frontend/generated/jar-resources/contextMenuConnector.js';
import 'Frontend/generated/jar-resources/contextMenuTargetConnector.js';
import '@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js';
import '@vaadin/number-field/src/vaadin-number-field.js';
import '@vaadin/date-picker/src/vaadin-date-picker.js';
import 'Frontend/generated/jar-resources/datepickerConnector.js';
import '@vaadin/text-area/src/vaadin-text-area.js';
import '@vaadin/date-time-picker/src/vaadin-date-time-picker.js';
import '@vaadin/tabs/src/vaadin-tabs.js';
import '@vaadin/select/src/vaadin-select.js';
import 'Frontend/generated/jar-resources/selectConnector.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import '@vaadin/vaadin-lumo-styles/color-global.js';
import '@vaadin/vaadin-lumo-styles/typography-global.js';
import '@vaadin/vaadin-lumo-styles/sizing.js';
import '@vaadin/vaadin-lumo-styles/spacing.js';
import '@vaadin/vaadin-lumo-styles/style.js';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset.js';
import 'Frontend/generated/jar-resources/ReactRouterOutletElement.tsx';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === 'fa70886bfa6f8c4345b833486c154aa5feb9a1899c31b8ea7d738a84ede77512') {
    pending.push(import('./chunks/chunk-787f2f9ca55c506a86c0ce051d5e3d31663ef1fc9f7204fc4b582f352de2ed1a.js'));
  }
  if (key === '69a0d830914adc3d66af468eea1f3d0c0e3051e463c9e112f54852951cda76d5') {
    pending.push(import('./chunks/chunk-dc3bfb1902eb7223519bda70bcffe59295fb1bc638c25fa25158c26a0482be0e.js'));
  }
  if (key === '29256c2d1feb742b71fdaf41de0183fa6f5f7e70cd2be7390bc92c1856623f1d') {
    pending.push(import('./chunks/chunk-aa59c2ce055e16ab0a2a469fd74a290e689040c0e4e9e91bf491a4eb75e5a426.js'));
  }
  if (key === '83f27cbee189a6fb0dbf330a04afd10e4fdcfb276b5fd1e429eb64e919407a94') {
    pending.push(import('./chunks/chunk-d0144274cffa33b89c2a2de4c8d790ddc4765fbd8ca530dd542eb908fdab4e6c.js'));
  }
  if (key === '1b065c477295a19a59538478096a8f726410ce01b8d61e2079f2ac1a3d6d05f0') {
    pending.push(import('./chunks/chunk-9dfb7f475f10b0378a3a41bebc64ff182cb0122ac9d2243202b4e2fb72b347e5.js'));
  }
  if (key === 'b08a6c519fc60204d64e905ae54dc4db97bfa1b28c8f7a8405903612e16a2930') {
    pending.push(import('./chunks/chunk-5fe32553a8465def2138e08c350b09a1071db3f4a42f9889c7750fac28f8aa16.js'));
  }
  if (key === '4448666b9139f7f1f2716099a627196f22cd4baaf48227d87c8f7895eb3b307a') {
    pending.push(import('./chunks/chunk-0a6a039df2ecbd0c8b7ecb7b4803ebf8186f2f2599617870204ae80605cd50b1.js'));
  }
  return Promise.all(pending);
}

window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}