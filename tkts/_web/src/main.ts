import "./style.css";

// import * as zktsShared from "./kotlin/zkts-shared.js";

import { AppState } from "zkts-shared";

// import * as zktsShared from "zkts-shared";


const state = new AppState(true, "video/mp4");



const outputa = document.querySelector<HTMLParagraphElement>("#outputa")!;
outputa.textContent = state.hello();

const outputb = document.querySelector<HTMLParagraphElement>("#outputb")!;
// outputb.textContent=state.helloSJS();
outputb.textContent=state.appSJS().hello();



const button = document.querySelector<HTMLButtonElement>("#toggle")!;


// output.textContent = "Hello from TypeScript!";


// outputb.textContent=state.appSJS().hello();



button.addEventListener("click", () => {
    outputb.textContent = "Button clicked";
});