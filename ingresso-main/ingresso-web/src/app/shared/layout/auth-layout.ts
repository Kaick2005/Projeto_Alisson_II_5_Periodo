import { Component } from '@angular/core';

@Component({
  selector: 'app-auth-layout',
  template: `
    <div class="auth-layout">
      <section class="story-panel" aria-labelledby="story-title">
        <div class="eyebrow">
          <span class="tiny-spark" aria-hidden="true">✿</span> SABORES QUE VIRAM MEMÓRIAS
        </div>
        <h1 id="story-title">Receitas simples.<br />Momentos com <em>sabor.</em></h1>
        <p class="story-description">
          Um caderno para guardar, preparar<br />e compartilhar o que você gosta.
        </p>
        <div class="ticket-scene" aria-hidden="true">
          <div class="orbit orbit-one"></div>
          <div class="orbit orbit-two"></div>
          <span class="scene-spark">✿</span><span class="scene-cross">+</span>
          <div class="recipe-book recipe-book-back"></div>
          <div class="recipe-book recipe-book-front">
            <div class="ticket-top"><span>receita de casa</span><span>01 · CADERNO</span></div>
            <div class="ticket-title">BOM<br />APETITE.</div>
            <div class="ticket-bottom">
              <span>FEITO PARA COMPARTILHAR</span>
              <div class="barcode"></div>
            </div>
            <div class="ticket-stub">
              <span>ANOTE SEUS SABORES</span><span>♡</span>
            </div>
          </div>
          <div class="scene-note"><span>↗</span> Um prato de cada vez.</div>
        </div>
        <div class="story-bottom"><span class="small-line"></span> Bem-vindo à cozinha.</div>
      </section>
      <section class="form-panel"><ng-content /></section>
    </div>
  `,
})
export class AuthLayout {}
