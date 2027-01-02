---
title: "O teclado em detalhe"
description: "Tudo sobre de Lëtzebuerger Clavier: sugestões, ditado, corretor, jogos e cartas, comparação com outros teclados, origem das palavras e instalação sem o Google Play."
image: /assets/og/partage-pt.png
lang: pt
---

<!-- Versão portuguesa (de Portugal) de en-detail.md (antigo index.md). Mesma ordem, mesmos números,
     mesmas imagens: quando a página inicial francesa muda, esta página, en.md
     e de.md acompanham. As páginas ligadas a partir daqui que só existem em
     francês estão assinaladas. Diferença voluntária: os cartões não mostram
     tradução das frases de exemplo em português, porque o corpus de tradução
     do Estado (ZLS) não tem português. -->

<nav class="site">
  <a href="pt.html">🏠 Início</a> ·
  <strong>🔎 Em detalhe</strong> ·
  <a href="#instalar">📲 Instalar</a> ·
  <a href="simulateur.html">⌨️ Experimentar online</a> ·
  <a href="en-detail.html" hreflang="fr" lang="fr">FR</a> ·
  <a href="en-detail-en.html" hreflang="en" lang="en">EN</a> ·
  <a href="en-detail-de.html" hreflang="de" lang="de">DE</a> ·
  <strong>PT</strong> ·
  <button type="button" class="theme-toggle" aria-label="Mudar para o modo escuro">🌙</button>
</nav>

<!-- Antiga página inicial portuguesa, até 2026-11-25. A página inicial para
     todos é agora pt.html (gerada a partir de index.html); esta página guarda o detalhe. -->

# O teclado em detalhe

<p class="chapo"><strong>O problema não é a sua escrita em luxemburguês: é
o seu teclado, que não conhece a língua.</strong> De Lëtzebuerger
Clavier propõe-lhe as palavras enquanto escreve, põe os acentos e as maiúsculas
por si e escreve o que lhe diz. As suas palavras luxemburguesas deixam
finalmente de aparecer sublinhadas a vermelho nas suas mensagens.</p>

<p class="chapo-note">Gratuito · sem publicidade · nada do que escreve sai do
seu telemóvel</p>

<p class="chapo-note"><a href="simulateur.html">Experimente-o primeiro no
navegador</a>, sem instalar nada. Para o usar nas suas mensagens, instale depois
a aplicação Android.</p>

<p style="text-align:center;margin:20px 0 8px;"><a href="#instalar"
   class="btn-installer">📲 Instalar no meu telemóvel</a></p>

## O teclado em ação

<div style="display:flex;justify-content:center;margin:24px 0;">
  <figure style="margin:0;max-width:420px;text-align:center;">
    <img src="Screenshots/lux_clavier_demo.gif" style="width:100%;border-radius:8px;"
         alt="Animação: a frase «Ech hunn op der Schueberfouer Gromperekichelcher giess» escrita no teclado QWERTZ. Um círculo azul segue o dedo. Depois de «op der» a barra propõe palavras para continuar, e «Schueberfouer», «Gromperekichelcher» e depois «giess» são completadas com um toque a partir da barra de sugestões.">
    <figcaption>
      «Ech hunn op der Schueberfouer Gromperekichelcher giess»
      (comi panquecas de batata na Schueberfouer): a barra propõe a continuação
      depois de «op der» e completa as palavras longas com um toque.
    </figcaption>
  </figure>
</div>

<div style="display:flex;justify-content:center;gap:16px;flex-wrap:wrap;margin:24px 0;">
  <figure style="margin:0;flex:1 1 220px;max-width:300px;text-align:center;">
    <img src="Screenshots/lux_suggestions.png" style="width:100%;border-radius:6px;"
         alt="Barra de sugestões ao escrever «Moi»: Moien, Moie e Moies, a vermelho">
    <figcaption>Sugestões em luxemburguês</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 220px;max-width:300px;text-align:center;">
    <img src="Screenshots/lux_accents.png" style="width:100%;border-radius:6px;"
         alt="Toque longo na tecla e mostrando é, ë, è e ê">
    <figcaption>Acentos com um toque longo</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 220px;max-width:300px;text-align:center;">
    <img src="Screenshots/lux_numerique.png" style="width:100%;border-radius:6px;"
         alt="Modo de números e símbolos do teclado">
    <figcaption>Números e símbolos</figcaption>
  </figure>
</div>

O teclado usa as três cores da bandeira: o branco para as letras, o vermelho
para o que age (Enter, mudança de modo) e o azul-celeste para a barra de espaço
e a pontuação.

## O ditado por voz 🎙️

Toque no microfone, à direita da barra de sugestões, e fale: o texto escreve-se
enquanto fala, com pontuação e maiúsculas. O microfone fecha-se sozinho quando
para de falar.

<div style="display:flex;justify-content:center;margin:24px 0;">
  <figure style="margin:0;max-width:540px;text-align:center;">
    <img src="newsletter/2026-10/mail/micro-mots.gif" style="width:100%;height:auto;border-radius:8px;"
         width="540" height="228" loading="lazy"
         alt="Um microfone vermelho pulsa durante o ditado, e as palavras da frase «Op der Kiermes iessen ech ëmmer Gromperekichelcher mat Äppelkompott.» aparecem uma a uma no balão de fala">
    <figcaption>
      «Op der Kiermes iessen ech ëmmer Gromperekichelcher mat Äppelkompott»
      (na quermesse como sempre panquecas de batata com puré de maçã): o texto
      escreve-se enquanto se fala.
    </figcaption>
  </figure>
</div>

O reconhecimento é feito pelo **[LuxASR](https://luxasr.uni.lu)**, o serviço de
reconhecimento de voz da **Universidade do Luxemburgo**. Por isso é preciso
ligação à Internet:

- a sua voz só é enviada **durante o ditado**, depois de tocar no microfone, e
  nunca a partir de um campo de palavra-passe;
- vai diretamente para a Universidade, no Luxemburgo, que a transforma em texto
  sem a guardar nem a usar para treinar os seus modelos;
- sem rede, o microfone aparece riscado; numa rede demasiado lenta, o teclado
  avisa-o em vez de o deixar falar para o vazio.

Não é infalível: releia antes de enviar. Os pormenores estão na
[política de privacidade](privacy/privacy-policy.html#dictee-vocale) (em
francês).

## O que o fazia hesitar, e o que mudou

<table class="objections">
  <tr>
    <td>🤔 <strong>«O meu telemóvel corrige o meu luxemburguês para alemão»</strong></td>
    <td>Já não. Este teclado nunca substitui uma palavra por outra: as suas
    letras continuam a ser suas. E o seu corretor, uma vez ativado, deixa de
    sublinhar as suas palavras a vermelho nas Mensagens, nas notas e nas suas
    aplicações de conversa.</td>
  </tr>
  <tr>
    <td>😬 <strong>«Nunca tenho a certeza da ortografia»</strong></td>
    <td>O teclado propõe-lhe as formas do <em>Lëtzebuerger Online
    Dictionnaire</em>, o dicionário oficial da língua: 123 297 palavras
    reconhecidas. Não inventa nada, escolhe.</td>
  </tr>
  <tr>
    <td>😤 <strong>«O ë está escondido num menu»</strong></td>
    <td>Aqui não. Os três sinais que sustentam a língua, <strong>é</strong>,
    <strong>ä</strong> e <strong>ë</strong>, têm cada um a sua tecla, tal como
    o apóstrofo da elisão (<em>d'Land</em>, <em>s'Kanner</em>). Escreva só
    «letzebuergesch»: o teclado propõe «Lëtzebuergesch».</td>
  </tr>
  <tr>
    <td>🤷 <strong>«De qualquer forma, isso não se escreve»</strong></td>
    <td>Escreve-se: língua nacional desde 1984, ortografia fixada pelo Zenter
    fir d'Lëtzebuerger Sprooch, dicionário do Estado online. Este teclado
    assenta em 186 204 frases realmente escritas em luxemburguês, e
    <a href="corpus.html">diz quais</a> (em francês).</td>
  </tr>
</table>

As letras seguem a disposição **QWERTZ**, a dos teclados físicos no Luxemburgo.
O teclado é **gratuito, de código aberto e sem publicidade**, e a escrita
funciona totalmente offline: corre no navegador para o experimentar e
instala-se no Android para o dia a dia.

## O que ele sabe fazer

### Sopra-lhe as palavras

O teclado reconhece **123 297 formas** e **27 746 contextos** de previsão.
Depois de um espaço, propõe a continuação provável da sua frase a partir das
duas palavras que acabou de escrever, não apenas da última.

As sugestões em luxemburguês aparecem primeiro. Para meter palavras francesas
nas suas frases, ligue «Sugestões em francês» nas Definições do teclado: uma
segunda fila, a azul, propõe-nas a partir da terceira letra, e «ech hunn eng
réunion muer» escreve-se sem mudar de teclado. A opção está desligada por
predefinição, e o lado francês limita-se de propósito às palavras mais comuns:
está lá para os empréstimos, não para redigir em francês.

### Perdoa os erros de escrita

Uma letra esquecida, uma letra a mais, uma tecla ao lado: as sugestões aparecem
na mesma. E pode escrever sem sinais diacríticos: escreva «letzebuergesch», o
teclado propõe «Lëtzebuergesch».

As maiúsculas e minúsculas são respeitadas, e as palavras que usa muitas vezes
sobem sozinhas.

### Corrige em todo o lado, não só no teclado

Vem com um corretor ortográfico do sistema: uma vez ativado, as suas palavras
luxemburguesas deixam de aparecer sublinhadas a vermelho nas Mensagens, nas
Notas ou na sua aplicação de conversa.

### Ajuda-o a progredir

**Os jogos não são um enfeite ao lado do teclado: dão-lhe uma razão para
continuar a escrever em luxemburguês.** Cada partida traz-lhe uma palavra que
não teria procurado, e cada palavra ganha vai para uma coleção que se revê
sozinha.

Cada palavra que usa faz subir o seu nível, de **Ufänger** a
**Sproochemeeschter**, conforme a parte do dicionário que já utilizou. Nove
jogos completam o percurso: **Wuertsich** (sopa de letras), **Wuertmix**
(palavras baralhadas), **Wuertriet**, em que adivinha uma palavra de cinco
letras em seis tentativas, **Wuertlück**, uma frase luxemburguesa autêntica a
que falta uma palavra, **Zuelwuert**, em que escreve por extenso os números de 0 a
100 ou o resultado de uma conta, **Kräizwuert**, palavras cruzadas com pistas em português,
**Wuertplaz**, uma grelha vazia e uma lista de palavras para lá colocar,
**Fuedem**, em que liga com um traço letras dispostas em círculo, e
**Ouerwuert**, uma frase para ouvir e depois pôr por ordem.

<div style="display:flex;justify-content:center;gap:14px;flex-wrap:wrap;margin:24px 0;">
  <figure style="margin:0;flex:1 1 160px;max-width:220px;text-align:center;">
    <img src="Screenshots/lux_niveaux.png" style="width:100%;border-radius:6px;"
         alt="Ecrã de progresso: nível Klengen, 1 % do dicionário descoberto, palavra do dia e palavras a descobrir">
    <figcaption>Progresso e palavra do dia</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 160px;max-width:220px;text-align:center;">
    <img src="Screenshots/lux_wuertsich.gif" style="width:100%;border-radius:6px;"
         alt="Animação Wuertsich: o dedo traça MANN na vertical e depois ËMFELD na diagonal na grelha da sopa de letras; as casas ficam verdes e as palavras são assinaladas na lista">
    <figcaption>Wuertsich · sopa de letras</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 160px;max-width:220px;text-align:center;">
    <img src="Screenshots/lux_wuertmix.gif" style="width:100%;border-radius:6px;"
         alt="Animação Wuertmix: as letras são recolocadas uma a uma para formar «Ofgesat» (destituído), cuja primeira e última letras são dadas, e a resposta é validada">
    <figcaption>Wuertmix · palavras baralhadas</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 160px;max-width:220px;text-align:center;">
    <img src="Screenshots/lux_wuertriet.gif" style="width:100%;border-radius:6px;"
         alt="Animação Wuertriet: duas palavras escritas no teclado luxemburguês e validadas; as letras ficam verdes, laranja ou cinzentas conforme a posição">
    <figcaption>Wuertriet · uma palavra em seis tentativas</figcaption>
  </figure>
</div>

### As palavras ganhas ficam consigo

Uma palavra encontrada num dos nove jogos não desaparece com a partida:
torna-se uma **carta** no **Mäi Carnet**, entregue no fim do jogo numa
saqueta, tanto mais espetacular quanto mais rara for a carta. Cada carta mostra
o significado da palavra na sua língua, uma frase de exemplo do dicionário
oficial, as outras formas da mesma família e a sua raridade, ou seja, a sua
posição real no corpus.

E cada carta abre uma **janela sobre o país**: a Rout Bréck, Veianen, a Musel,
a Schueberfouer… A hora da paisagem diz a raridade, de manhã para uma carta
comum, noite estrelada para uma muito rara, e o metal da moldura repete-o, do
estanho ao ouro. A estação é a do dia em que a ganhou: aberta, a carta de
inverno deixa cair a sua neve, e abanar o telemóvel fá-la rodopiar. Um **selo
«GELÉIERT»** marca as palavras aprendidas, uma **pena** as que escreveu numa
mensagem.

A coleção organiza-se em **séries** para completar, como uma caderneta: as
paisagens, os 101 números, as ilustrações, os nove jogos. Uma carta pode ser
**partilhada** como imagem, ou **cedida** de mão em mão: dois telemóveis lado a
lado, um só código QR, e a carta sai da sua coleção para a outra, sem passar
pela Internet.

<div style="display:flex;justify-content:center;gap:18px;flex-wrap:wrap;margin:24px 0;">
  <figure style="margin:0;flex:1 1 300px;max-width:420px;text-align:center;">
    <img src="Screenshots/lux_carnet_paysages.png" style="width:100%;border-radius:8px;"
         alt="À esquerda, a coleção: cada miniatura mostra uma paisagem do Luxemburgo, a roda gigante da Schueberfouer, a cidade e as suas torres, a cidade ao fim da tarde, o sol na neve. À direita, a carta «Brëll» aberta: uns óculos diante da cidade ao anoitecer, sob a neve, numa moldura de prata">
    <figcaption>Cada carta abre sobre um lugar do país, à hora da sua raridade (aplicação em francês)</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 300px;max-width:420px;text-align:center;">
    <img src="Screenshots/lux_echange_vol.gif" style="width:100%;border-radius:8px;"
         alt="Uma troca de cartas, os dois telemóveis lado a lado: quem dá toca em «Ceder» e confirma, aparece um código; quem recebe toca em «Receber», aponta a câmara para o código, e a carta «Mantel» chega à sua coleção (o voo da carta é uma ilustração)">
    <figcaption>Ceder uma carta: um só código QR, e ela muda de coleção (aplicação em francês)</figcaption>
  </figure>
</div>

Depois, as cartas voltam sozinhas, através da **Caixa de revisão**: seis
compartimentos, um dia, três dias, uma semana, duas semanas, um mês, três
meses, e a palavra fica aprendida e sai da fila. Vira a carta, dá-se uma nota e
ela avança um compartimento ou, se não sabia, volta ao primeiro.

<div style="display:flex;justify-content:center;gap:18px;flex-wrap:wrap;margin:24px 0;">
  <figure style="margin:0;flex:1 1 300px;max-width:420px;text-align:center;">
    <img src="Screenshots/lux_eventail.png" style="width:100%;border-radius:8px;"
         alt="Dois ecrãs da revisão: à esquerda a caixa com sete compartimentos, de «1 dia» a «aprendida», com o botão Rever 12 cartas; à direita as cartas de um compartimento abertas em leque">
    <figcaption>A caixa, compartimento a compartimento</figcaption>
  </figure>
  <figure style="margin:0;flex:0 0 auto;max-width:190px;text-align:center;">
    <img src="Screenshots/lux_revision.gif" style="width:100%;border-radius:8px;"
         alt="Animação: uma carta da coleção é virada, avaliada e passa do compartimento «1 dia» para o compartimento «3 dias»">
    <figcaption>Uma carta que se sabia</figcaption>
  </figure>
</div>

**E o teclado serve de exame.** Se voltou a escrever a palavra nas suas
mensagens desde a última revisão, a carta sobe um compartimento sem que lhe
perguntem nada: a língua escrita a sério conta mais do que a língua recitada.
Essa contagem fica no telemóvel, num ficheiro que nem a cópia de segurança do
Android leva.

### Não sabe nada sobre si

<div class="promesse" markdown="1">

🔒 **O que escreve não sai do seu telemóvel.** Sem conta, sem servidor nosso: a
escrita, as sugestões, o corretor e os jogos funcionam sem rede. Há uma única
exceção, e ela vê-se: o **ditado por voz**. Quando toca no microfone, a sua voz
vai para a Universidade do Luxemburgo, que a transforma em texto sem a guardar;
sem esse toque, nada é enviado. A própria cópia de segurança do Android só
envia as suas definições, vibração, som e tema, nem as suas palavras nem o seu
progresso. O código é público e verificável, e a
[política de privacidade](privacy/privacy-policy.html) (em francês) di-lo com
todas as letras.

</div>

Só contam para o progresso as palavras que já estão no dicionário: uma
palavra-passe, um nome ou um número não estão lá e, por isso, nunca são
registados. O teclado desliga-se sozinho nos campos de palavra-passe.

## Verifique já, sem instalar nada

Escreva uma palavra neste teclado de teste: é o verdadeiro dicionário e são as
verdadeiras sugestões da aplicação, carregados no seu navegador. Comece por
«lëtz», ou por «op der» seguido de um espaço para ver chegar a continuação da
frase.

<div class="essai">
  <iframe src="simulateur.html?embed=1" width="380" height="620" loading="lazy"
          title="Teclado de teste de de Lëtzebuerger Clavier"
          style="border:0;max-width:100%;"></iframe>
</div>

<p class="note" style="text-align:center;">O teclado de teste tem a sua
<a href="simulateur.html">página completa</a> (em francês), com a demonstração
automática e o contador de toques poupados.</p>

## Instalar

<div style="display:flex;justify-content:center;align-items:center;gap:36px;
            flex-wrap:wrap;margin:28px 0 12px;">
  <div style="text-align:center;flex:1 1 340px;max-width:430px;">
    <a href="https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard&hl=pt-PT&referrer=utm_source%3Dsite%26utm_medium%3Daccueil-pt%26utm_campaign%3Dinstaller"
       class="btn-installer">📲 Instalar no meu telemóvel</a>
    <p style="margin:16px 0 0;">
      A aplicação instala-se a partir do Google&nbsp;Play, como qualquer outra:
      com um toque e com atualizações automáticas.
    </p>
    <p class="rassurance">
      O Android vai mostrar um aviso quando ativar o teclado. Aparece com
      <strong>todos</strong> os teclados, sem exceção, e este não envia nada do
      que escreve.
    </p>
  </div>
  <figure style="margin:0;text-align:center;">
    <a href="https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard&hl=pt-PT&referrer=utm_source%3Dsite%26utm_medium%3Daccueil-pt%26utm_campaign%3Dinstaller">
      <img src="assets/qr-luxkeyb-store.png"
           alt="Código QR que abre a página de de Lëtzebuerger Clavier no Google Play"
           width="176" height="176"
           style="display:block;width:176px;height:176px;background:#fff;
                  border-radius:8px;padding:6px;box-sizing:border-box;">
    </a>
    <figcaption>
      Ou leia este código com o seu telemóvel
    </figcaption>
  </figure>
</div>

<div class="sortie" data-etat="sortie">
  <link rel="stylesheet" href="assets/fredoka-embed.css">
  <link rel="stylesheet" href="assets/countdown.css">

  <p class="sortie__eyebrow">Google Play · lançamento público</p>
  <p class="sortie__titre">🎉 Aberto a todos desde 28 de setembro de 2026</p>
  <p class="sortie__date">
    O teclado instala-se a partir do Google Play como qualquer outra aplicação,
    sem passar pelo programa de teste.
  </p>

  <ol class="sortie__etapes" aria-label="Publicação no Google Play, concluída">
    <li class="fait">Escolha dos países e regiões</li>
    <li class="fait">Criação da versão</li>
    <li class="fait">Pré-visualização e confirmação da versão</li>
    <li class="fait">Envio da versão à Google para análise</li>
    <li class="fait">
      <span class="sortie__etape-titre">Publicação no Google Play</span>
      <p class="sortie__pied">
        Está feito:
        <a href="https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard&amp;hl=pt-PT&amp;referrer=utm_source%3Dsite%26utm_medium%3Daccueil-pt%26utm_campaign%3Dsortie">abrir a página no Google Play</a>.
      </p>
    </li>
  </ol>
</div>

<details>
  <summary>Instalar sem passar pelo Google Play</summary>
  <p>É possível, instalando o ficheiro à mão:
  <a href="#instalar-sem-passar-pelo-google-play">ver como</a>.
  Android 7.0 ou mais recente · cerca de 7 MB · o que escreve não sai do telemóvel.</p>
</details>

### Depois de instalada, o que acontece?

1. **A aplicação abre-se** e dá-lhe as boas-vindas.
2. **Guia-o passo a passo** para ativar o teclado e depois escolhê-lo como
   teclado do seu telemóvel. Cada passo fica assinalado quando está feito.
3. **Experimenta-o logo ali**, num campo feito para isso, antes de o usar nas
   suas mensagens.

A aplicação fala português, francês, alemão, inglês ou luxemburguês: escolha a
sua no fundo das Definições do teclado, mesmo que o telemóvel esteja noutra
língua.

<div style="display:flex;justify-content:center;margin:24px 0;">
  <figure style="margin:0;max-width:260px;text-align:center;">
    <img src="Screenshots/lux_onboarding.png" style="width:100%;border-radius:6px;"
         alt="Percurso de instalação da aplicação: passos assinalados e campo para experimentar o teclado">
    <figcaption>Os três passos guiados, na aplicação (em francês)</figcaption>
  </figure>
</div>

## Comparado com outros teclados

O luxemburguês não falta em nenhum dos grandes teclados: o Gboard, o SwiftKey e
o teclado Samsung oferecem-no os três, verificado nas próprias aplicações. Mas
nenhum foi **feito** para ele: na Samsung, `lb` é uma das 691 línguas do
catálogo, servida pelo QWERTZ genérico e sem dicionário publicado. E os
teclados livres que aceitam um dicionário luxemburguês baseiam-se numa lista de
palavras parada desde 2013, sem previsão da palavra seguinte.

<div class="table-scroll" markdown="1">

| | **De Lëtzebuerger Clavier** | Gboard | Teclado Samsung | SwiftKey | HeliBoard | AnySoftKeyboard |
|---|---|---|---|---|---|---|
| Luxemburguês disponível | **Sim** | Sim, verificado na aplicação | Sim, verificado no S24 Ultra | Sim, lista oficial da Microsoft | Sim, dicionário a acrescentar | Sim, pacote separado |
| Pensado para o luxemburguês | **Sim**, é a sua única razão de ser | Uma língua entre 100+ | Uma língua entre 691 | Uma língua entre 700+ | Dicionário a acrescentar | Pacote separado a instalar |
| Disposição própria da língua | **Sim**, QWERTZ com `é` `ä` `ë` em teclas próprias | Sim, `é` `ä` `ë` em teclas próprias | Não, QWERTZ genérico | — | — | — |
| Dicionário luxemburguês | **123 297 formas**, corpus 2026 + LOD | Não divulgado | Não divulgado | Não divulgado | 71 255 palavras, paradas em 2013 | Não divulgado |
| Previsão da palavra seguinte | **Sim**, 27 746 contextos | Sim | Sim | Sim | Não, em luxemburguês | Básica |
| Previsão medida num Galaxy A21s | 20,2 % de palavras certas entre as 3 | 13,4 % | 17,7 % | — | — | — |
| Duas línguas sem configurar nada | **Sim**, duas filas `LB` e `FR` em simultâneo | Até 3 línguas, a ativar | Várias línguas, a ativar | Até 5 línguas, a ativar | 1 língua secundária, a ativar | — |
| Perdoa erros de escrita | **Sim** | Sim | Sim | Sim | Sim | Sim |
| Escrita sem sinais diacríticos | **Sim** | — | — | — | — | — |
| Corretor do sistema (lb) | **Sim** | Sim | No teclado | — | Não | Não |
| Acesso à Internet | **Só para o ditado**, a escrita fica no telemóvel | Sim | Sim | Sim | Não | Não |
| Código aberto | **Sim**, MIT | Não | Não | Não | Sim | Sim |
| Jogos e progresso | **Sim**, 9 jogos, 8 níveis | Não | Não | Não | Não | Não |
| Escrita deslizando o dedo | Não | Sim | Sim | Sim | Biblioteca a acrescentar | Gestos |
| Ditado por voz em luxemburguês | **Sim**, pelo LuxASR (Universidade do Luxemburgo), com ligação | Não | Não | Não | Não | Não |
| Tema escuro | **Sim** | Sim | Sim | Sim | Sim | Sim |

</div>

<p class="note">«—»: não verificado. Números recolhidos em agosto de 2026;
coluna Samsung recolhida em setembro de 2026 no catálogo de línguas do teclado
Samsung instalado no Galaxy S24 Ultra (One UI 7, build
<code>S928BXXS4BYEC</code>); o dicionário luxemburguês dos teclados livres vem
do <a href="https://codeberg.org/Helium314/aosp-dictionaries">repositório de dicionários AOSP</a>.
A linha «previsão medida» vem de testes de escrita num Galaxy A21s (o nosso
teclado e o Samsung a 8 de setembro de 2026, o Gboard 18.2.4 a 20): 322
fronteiras de palavras em frases do corpus ZLS, em que a palavra seguinte tem de
aparecer entre as três sugestões mostradas antes de se ter escrito uma única das
suas letras. A diferença para o teclado Samsung não é estatisticamente
significativa: na previsão pura, os dois estão empatados, e o Gboard sai-se pior
do que ambos. Método, dados brutos e limites na
<a href="comparatif.html#les-trois-claviers-mesurés-sur-le-même-galaxy">comparação</a> (em francês).</p>

O teclado da Apple não aparece nesta tabela porque ainda não propõe o
luxemburguês: veja a
[comparação detalhada com o Gboard e a Apple](comparatif.html) (em francês).

**O que ainda não faz.** Não escreve deslizando o dedo, não dita sem ligação e
não tem dicionário alemão ao lado do francês. Estas falhas são reais e
conhecidas; estão no topo da lista de tarefas.

## De onde vêm as sugestões

O dicionário e os n-gramas são gerados a partir de dois conjuntos de dados
abertos: o [LuxAlign](https://huggingface.co/datasets/fredxlpy/LuxAlign),
180 342 frases de imprensa que trazem o vocabulário, e o
[LETZ](https://huggingface.co/datasets/fredxlpy/LETZ), as frases de exemplo do
*Lëtzebuerger Online Dictionnaire*, a única fonte do registo do dia a dia.

O processamento volta a correr a cada versão, por isso as sugestões acompanham
o uso real da língua em vez de uma lista parada. Os pormenores dos corpora, das
medições e das citações estão na [página dos corpora](corpus.html) (em
francês).

## Instalar sem passar pelo Google Play

Se preferir não passar pelo Google Play, o ficheiro de instalação (o «APK»)
pode ser instalado à mão.

<div style="display:flex;justify-content:center;align-items:center;gap:28px;
            flex-wrap:wrap;margin:24px 0;">
  <a href="https://github.com/famibelle/LuxKeyb/releases/latest/download/LetzebuergeschClavier-latest.apk"
     class="btn">📲 Descarregar o APK mais recente</a>
  <figure style="margin:0;text-align:center;">
    <a href="https://github.com/famibelle/LuxKeyb/releases/latest/download/LetzebuergeschClavier-latest.apk">
      <img src="assets/qr-luxkeyb-apk.png"
           alt="Código QR que descarrega diretamente o APK da versão mais recente de de Lëtzebuerger Clavier"
           width="150" height="150"
           style="display:block;width:150px;height:150px;background:#fff;
                  border-radius:8px;padding:6px;box-sizing:border-box;">
    </a>
    <figcaption>
      Leia o código: a transferência começa
    </figcaption>
  </figure>
</div>

1. Descarregue o ficheiro com o botão ou o código QR acima: em ambos os casos a
   transferência começa logo. Todas as versões continuam listadas na
   [página de versões](https://github.com/famibelle/LuxKeyb/releases).
2. Autorize a instalação a partir desta fonte, se o Android o pedir.
3. Abra a aplicação: ela guia-o como descrito acima.

Também aqui o Android mostra um aviso genérico, apresentado para **qualquer**
teclado, sobre a possível recolha do que escreve. É normal, e o guia da
aplicação, no fundo do separador Haut, explica porque é que este não pode
enviar nada para lado nenhum.

## Contribuir

O código está no [GitHub](https://github.com/famibelle/LuxKeyb) com licença
MIT.

Falta uma palavra, uma sugestão não acerta, uma tecla incomoda? Abra uma
[issue](https://github.com/famibelle/LuxKeyb/issues) ou use o
[formulário de comentários](feedbacks_form.html). O dicionário melhora
sobretudo graças a estas indicações.

<div class="inscription-lettre" lang="pt"><noscript><p><a href="https://59665626.sibforms.com/v2/serve/MUIFALrEewAgsgtfo-dwb_9JQPAch_GA_70rnty6I5FXP1G8XZkCKnFCXg2jgbkS3kMxU71nj9W0CD8pnV7LMwFctUPH42j0f48L7aRdz58oUqOC19FIoqG05SL6y2RPcSddU_pNkSYPkjZOEjbUowpBz8TWutOi3x84W_0KjrMg3YZPWlc-_HEFW8y9bUJagnxca5aTIfl63dqXAw==">Inscrever-se na newsletter</a></p></noscript></div>
<script defer src="assets/inscription-lettre.js"></script>

---

## Para saber mais

<p class="liens-secondaires">
  <a href="nouveautes-pt.html">🎁 Novidades</a> ·
  <a href="labs.html">🔬 Labs</a> (FR) ·
  <a href="ambassadeurs.html">📣 Embaixadores</a> (FR) ·
  <a href="supports-communication.html">🖨️ Cartazes e folhetos</a> (FR) ·
  <a href="privacy/privacy-policy.html">🔒 Privacidade</a> (FR) ·
  <a href="feedbacks_form.html">💬 Escreva-nos</a> ·
  <a href="https://github.com/famibelle/LuxKeyb">💻 GitHub</a>
</p>

---

<p align="center" class="note">Android e Google Play são marcas da Google LLC;
esta aplicação não é publicada nem aprovada pela Google.</p>

<p class="devise">Mir wëlle bleiwe wat mir sinn.</p>

<p class="devise-note">«Queremos continuar a ser o que somos.»<br>
É a isto que se junta ao instalá-la.</p>

<p align="center"><em>Feito no Luxemburgo com ❤️</em></p>
