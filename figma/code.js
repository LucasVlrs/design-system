// Run once in Figma Design as a development plugin.
const rgb = hex => ({
  r: parseInt(hex.slice(1, 3), 16) / 255,
  g: parseInt(hex.slice(3, 5), 16) / 255,
  b: parseInt(hex.slice(5, 7), 16) / 255
});
const paint = hex => [{ type: "SOLID", color: rgb(hex) }];
const C = {
  primary: "#5036D8", white: "#FFFFFF", text: "#202038",
  disabled: "#E1E1E7", muted: "#5C5E70", border: "#DDDDE8",
  canvas: "#F5F4FA"
};
const font = { family: "Inter", style: "Regular" };
const medium = { family: "Inter", style: "Medium" };
let page;

function text(value, size, color, weight = font) {
  const n = figma.createText();
  n.fontName = weight;
  n.fontSize = size;
  n.characters = value;
  n.fills = paint(color);
  return n;
}

function iconMaster(name, path, x) {
  const c = figma.createComponent();
  page.appendChild(c);
  c.name = name;
  c.resize(24, 24);
  c.fills = [];
  const svg = '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"><path fill="#5036D8" d="' + path + '"/></svg>';
  const v = figma.createNodeFromSvg(svg);
  c.appendChild(v);
  v.x = 0; v.y = 0;
  v.constraints = { horizontal: "SCALE", vertical: "SCALE" };
  for (const child of v.findAll(n => n.type === "VECTOR")) {
    child.constraints = { horizontal: "SCALE", vertical: "SCALE" };
  }
  c.x = x; c.y = 0;
  return c;
}

function iconInstance(master, size, color) {
  const n = master.createInstance();
  n.resize(size, size);
  for (const v of n.findAll(n => n.type === "VECTOR")) v.fills = paint(color);
  return n;
}

function horizontal(n) {
  n.layoutMode = "HORIZONTAL";
  n.primaryAxisAlignItems = "CENTER";
  n.counterAxisAlignItems = "CENTER";
  n.clipsContent = false;
}

function changeTo(destination, duration) {
  return {
    type: "NODE", navigation: "CHANGE_TO", destinationId: destination.id,
    transition: { type: "SMART_ANIMATE", duration, easing: { type: "EASE_OUT" } }
  };
}

async function buttons(arrow) {
  const sizes = [
    { name: "small", height: 36, pad: 12, font: 14, icon: 16 },
    { name: "medium", height: 44, pad: 16, font: 16, icon: 20 },
    { name: "large", height: 52, pad: 20, font: 18, icon: 24 }
  ];
  const entries = [], labels = [], icons = [], pairs = [];
  for (const type of ["primary", "secondary"]) {
    for (const state of ["enabled", "disabled"]) {
      for (const position of ["none", "icon_left", "icon_right"]) {
        for (const size of sizes) {
          const variants = [];
          for (const press of state === "enabled" ? ["rest", "pressed"] : ["rest"]) {
            const pressed = press === "pressed";
            const c = figma.createComponent();
            c.name = "Type=" + type + ", Size=" + size.name + ", State=" + state +
              ", Icon=" + position + ", Press=" + press;
            horizontal(c);
            c.primaryAxisSizingMode = "AUTO";
            c.counterAxisSizingMode = "AUTO";
            c.minHeight = size.height + (pressed ? 2 : 0);
            c.paddingLeft = c.paddingRight = size.pad + (pressed ? 1 : 0);
            c.paddingTop = c.paddingBottom = 6 + (pressed ? 1 : 0);
            c.itemSpacing = 8;
            c.cornerRadius = 10;
            c.effects = [];
            const disabled = state === "disabled";
            const primary = type === "primary";
            const foreground = disabled ? C.muted : primary ? C.white : C.primary;
            c.fills = paint(disabled && primary ? C.disabled : primary ? C.primary : C.white);
            c.strokes = primary ? [] : paint(disabled ? "#A5A5B0" : C.primary);
            c.strokeWeight = 1;
            c.strokeAlign = "INSIDE";
            const icon = iconInstance(arrow, size.icon, foreground);
            icon.name = "Icon";
            icon.visible = position !== "none";
            const label = text("Ação", size.font, foreground, medium);
            label.name = "Label";
            c.appendChild(label);
            c.insertChild(position === "icon_right" ? 1 : 0, icon);
            labels.push(label); icons.push(icon);
            entries.push(c); variants.push(c);
          }
          if (variants.length === 2) pairs.push(variants);
        }
      }
    }
  }
  const set = figma.combineAsVariants(entries, page);
  set.name = "Button";
  const labelProp = set.addComponentProperty("Text", "TEXT", "Ação");
  const showProp = set.addComponentProperty("Show label", "BOOLEAN", true);
  const iconProp = set.addComponentProperty("Icon swap", "INSTANCE_SWAP", arrow.id);
  labels.forEach(n => { n.componentPropertyReferences = { characters: labelProp, visible: showProp }; });
  icons.forEach(n => { n.componentPropertyReferences = { mainComponent: iconProp }; });
  // Rows group Type, State and Icon. Each row contains all sizes.
  entries.forEach(c => {
    const p = Object.fromEntries(c.name.split(", ").map(s => s.split("=")));
    const r = ["primary", "secondary"].indexOf(p.Type) * 6 +
      ["enabled", "disabled"].indexOf(p.State) * 3 +
      ["none", "icon_left", "icon_right"].indexOf(p.Icon);
    const k = ["small", "medium", "large"].indexOf(p.Size) * 2 + (p.Press === "pressed" ? 1 : 0);
    c.x = 24 + k * 160; c.y = 24 + r * 78;
  });
  set.resize(1008, 984);
  set.x = 0; set.y = 100;
  for (const [rest, pressed] of pairs) {
    await rest.setReactionsAsync([{
      trigger: { type: "ON_PRESS" }, actions: [changeTo(pressed, 0.12)]
    }]);
  }
  return set;
}

async function topBars(back, action) {
  const entries = [], labels = [], actions = [], backControls = [], actionControls = [];
  function control(master, name) {
    const frame = figma.createFrame();
    frame.name = name;
    frame.resize(40, 40);
    horizontal(frame);
    frame.resize(40, 40);
    frame.fills = [];
    frame.appendChild(iconInstance(master, 24, C.primary));
    return frame;
  }
  for (const hasBack of [true, false]) {
    for (const hasAction of [true, false]) {
      const c = figma.createComponent();
      c.name = "Back=" + hasBack + ", Action=" + hasAction;
      c.resize(360, 56);
      horizontal(c);
      c.primaryAxisSizingMode = "FIXED";
      c.counterAxisSizingMode = "FIXED";
      c.resize(360, 56);
      c.paddingLeft = c.paddingRight = 8;
      c.itemSpacing = 8;
      c.fills = paint(C.white);
      c.strokes = paint(C.border);
      c.strokeWeight = 1;
      c.strokeAlign = "INSIDE";
      c.cornerRadius = 10;
      const left = control(back, "Back control");
      left.visible = hasBack;
      c.appendChild(left);
      const label = text("Título da tela", 18, C.text, medium);
      label.name = "Title";
      label.textAutoResize = "NONE";
      label.resize(100, 24);
      label.textTruncation = "ENDING";
      label.maxLines = 1;
      c.appendChild(label);
      label.layoutSizingHorizontal = "FILL";
      const right = control(action, "Action control");
      right.visible = hasAction;
      c.appendChild(right);
      entries.push(c); labels.push(label);
      actions.push(right.children[0]); backControls.push(left); actionControls.push(right);
    }
  }
  const set = figma.combineAsVariants(entries, page);
  set.name = "TopBar";
  const titleProp = set.addComponentProperty("Title", "TEXT", "Título da tela");
  const actionProp = set.addComponentProperty("Action icon", "INSTANCE_SWAP", action.id);
  labels.forEach(n => { n.componentPropertyReferences = { characters: titleProp }; });
  actions.forEach(n => { n.componentPropertyReferences = { mainComponent: actionProp }; });
  entries.forEach((c, i) => { c.x = 24; c.y = 24 + i * 76; });
  set.fills = paint(C.canvas);
  set.cornerRadius = 16;
  set.resize(408, 328);
  set.x = 1060; set.y = 100;
  for (const control of backControls) {
    if (control.visible) await control.setReactionsAsync([{
      trigger: { type: "ON_CLICK" }, actions: [{ type: "BACK" }]
    }]);
  }
  return { set, entries, actionControls };
}

async function main() {
  await figma.loadFontAsync(font);
  await figma.loadFontAsync(medium);
  page = figma.createPage();
  page.name = "Design System — Button e TopBar";
  await figma.setCurrentPageAsync(page);
  const arrow = iconMaster("Icons / Arrow right", "M4 11h12.17l-5.59-5.59L12 4l8 8-8 8-1.42-1.41L16.17 13H4z", 0);
  const back = iconMaster("Icons / Arrow left", "M20 13H7.83l5.59 5.59L12 20l-8-8 8-8 1.42 1.41L7.83 11H20z", 48);
  const dots = iconMaster("Icons / More", "M4 10a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm8 0a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm8 0a2 2 0 1 0 0 4 2 2 0 0 0 0-4z", 96);
  const buttonSet = await buttons(arrow);
  const top = await topBars(back, dots);
  const demo = figma.createFrame();
  demo.name = "Preview";
  demo.resize(420, 240);
  demo.fills = paint(C.canvas);
  demo.x = 1060; demo.y = 480;
  const bar = top.entries[0].createInstance();
  demo.appendChild(bar); bar.x = 16; bar.y = 16; bar.resize(388, 56);
  const button = buttonSet.children[0].createInstance();
  demo.appendChild(button); button.x = 16; button.y = 96;
  const hint = text("Segure o botão para ver a animação.", 14, C.muted);
  demo.appendChild(hint); hint.x = 16; hint.y = 160;
  const options = figma.createFrame();
  options.name = "Preview / Opções";
  options.resize(420, 160);
  options.fills = paint(C.white);
  options.x = 1510; options.y = 480;
  const optionsText = text("Opções da tela", 20, C.text, medium);
  options.appendChild(optionsText); optionsText.x = 20; optionsText.y = 20;
  const backText = text("Voltar", 16, C.primary, medium);
  options.appendChild(backText); backText.x = 20; backText.y = 72;
  await backText.setReactionsAsync([{ trigger: { type: "ON_CLICK" }, actions: [{ type: "BACK" }] }]);
  for (const control of top.actionControls) {
    if (control.visible) await control.setReactionsAsync([{
      trigger: { type: "ON_CLICK" },
      actions: [{ type: "NODE", navigation: "NAVIGATE", destinationId: options.id,
        transition: { type: "DISSOLVE", duration: 0.15, easing: { type: "EASE_OUT" } } }]
    }]);
  }
  figma.currentPage.selection = [demo];
  figma.viewport.scrollAndZoomIntoView([demo]);
  figma.closePlugin("Button e TopBar criados em uma nova página.");
}
main().catch(error => {
  console.error(error);
  figma.closePlugin("Não foi possível concluir: " + String(error));
});
