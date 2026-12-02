
// import "bootstrap/dist/css/bootstrap.min.css";
// import "./style.css";

import {
    initTemplatePicker,
    type TemplateCategory,
} from "./template-picker";

const categories: TemplateCategory[] = Array.from(
    { length: 5 },
    (_, categoryIndex) => ({
        id: `category-${categoryIndex + 1}`,
        title: [
            "文章寫作",
            "編程開發",
            "日常",
            "教育",
            "其他",
        ][categoryIndex],

        items: Array.from(
            { length: 10 },
            (_, itemIndex) => ({
                id: `item-${categoryIndex + 1}-${itemIndex + 1}`,
                title: `模板 ${itemIndex + 1}`,
                content:
                    `這是「${[
                        "文章寫作",
                        "編程開發",
                        "日常",
                        "教育",
                        "其他",
                    ][categoryIndex]}」中的模板 ${itemIndex + 1}。\n\n` +
                    "請在此處替換成實際需要插入的模板內容。",
            })),
    }),
);

void start_tplpicker_demo
export function start_tplpicker_demo(): void {
    initTemplatePicker({
        buttonIds: ["btnChooseTemplate"],
        textareaId: "txtContent",
        categories,
        title: "選擇內容模板",
    });
}

if (false) {

    // 可以在 DOM 載入完成後的任意業務時刻調用 start()。
    // 例如：頁面本身已經載入完畢。
    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", start_tplpicker_demo, {
            once: true,
        });
    } else {
        start_tplpicker_demo();
    }
}


/*




<button
  type="button"
  id="btnChooseTemplate"
  class="btn btn-primary"
>
  <span>選擇模板</span>
</button>

<div class="mt-3">
  <label for="txtContent" class="form-label">
    內容
  </label>

  <textarea
    id="txtContent"
    class="form-control"
    rows="10"
    placeholder="選擇模板後，內容將自動填入這裡"
  ></textarea>
</div>












*/