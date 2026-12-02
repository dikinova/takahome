
import { Modal } from "bootstrap";

export interface TemplateItem {
  id: string;
  title: string;
  content: string;
}

export interface TemplateCategory {
  id: string;
  title: string;
  items: TemplateItem[];
}

export interface TemplatePickerOptions {
  /** 可以傳入一個按鈕 ID，也可以傳入多個 */
  buttonIds: string | string[];

  /** 需要寫入內容的 textarea ID */
  textareaId: string;

  /** 全部大類及小類數據 */
  categories: TemplateCategory[];

  /** 可選：彈窗標題 */
  title?: string;
}

export function initTemplatePicker(
  options: TemplatePickerOptions,
): void {
  const buttonIds = Array.isArray(options.buttonIds)
    ? options.buttonIds
    : [options.buttonIds];

  const textarea = document.getElementById(options.textareaId);

  if (textarea == null || !(textarea instanceof HTMLTextAreaElement)) {
    console.log("warn33158 no textarea")
    return;
    if (false) {
      throw new Error(
        `找不到 textarea，或元素類型不正確：${options.textareaId}`,
      );
    }
  }

  // 避免入口函數重複調用時產生多個彈窗。
  const modalId = `template-picker-${Math.random()
    .toString(36)
    .slice(2)}`;

  const modalElement = document.createElement("div");
  modalElement.className = "modal fade template-picker";
  modalElement.id = modalId;
  modalElement.tabIndex = -1;
  modalElement.setAttribute("aria-hidden", "true");

  // 所有來自數據的文字都經過 HTML 轉義。
  const escapeHtml = (value: string) =>
    value.replace(/[&<>"']/g, (char) => {
      const entities: Record<string, string> = {
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;",
      };
      return entities[char];
    });

  modalElement.innerHTML = `
    <div class="modal-dialog modal-xl modal-dialog-centered
                modal-dialog-scrollable">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title">
            ${escapeHtml(options.title ?? "選擇內容模板")}
          </h5>
          <button type="button" class="btn-close"
                  data-bs-dismiss="modal"
                  aria-label="關閉"></button>
        </div>

        <div class="modal-body">
          <div class="template-layout">
            <nav class="template-categories nav nav-pills"
                 aria-label="模板大類"></nav>

            <section class="template-items"
                     aria-label="模板小類">
              <div class="template-items-heading">
                <h6 class="template-category-title mb-0"></h6>
                <span class="text-secondary small">
                  點擊卡片插入內容
                </span>
              </div>
              <div class="template-card-list"></div>
            </section>
          </div>
        </div>

        <div class="modal-footer">
          <button type="button" class="btn btn-outline-secondary"
                  data-bs-dismiss="modal">取消</button>
        </div>
      </div>
    </div>
  `;

  document.body.appendChild(modalElement);

  const modal = new Modal(modalElement, {
    backdrop: true,
    keyboard: true,
    focus: true,
  });

  const categoryNav =
    modalElement.querySelector<HTMLElement>(".template-categories")!;

  const categoryTitle =
    modalElement.querySelector<HTMLElement>(
      ".template-category-title",
    )!;

  const cardList =
    modalElement.querySelector<HTMLElement>(".template-card-list")!;

  let activeCategoryIndex = 0;

  function renderCategory(index: number): void {
    const category = options.categories[index];
    if (!category) return;

    activeCategoryIndex = index;
    categoryTitle.textContent = category.title;

    // 更新大類選中狀態。
    categoryNav.querySelectorAll<HTMLButtonElement>(
      "[data-category-index]",
    ).forEach((button) => {
      const selected =
        Number(button.dataset.categoryIndex) === index;

      button.classList.toggle("active", selected);
      button.setAttribute("aria-pressed", String(selected));
    });

    // 每次切換大類時重新繪製小類卡片。
    cardList.replaceChildren();

    for (const item of category.items) {
      const card = document.createElement("button");
      card.type = "button";
      card.className = "template-card";
      card.setAttribute("aria-label", `選擇模板：${item.title}`);

      const heading = document.createElement("span");
      heading.className = "template-card-title";
      heading.textContent = item.title;

      const description = document.createElement("span");
      description.className = "template-card-description";
      description.textContent = item.content;

      card.append(heading, description);

      const textarea2: HTMLTextAreaElement = textarea as HTMLTextAreaElement;


      card.addEventListener("click", () => {
        const textarea = textarea2;
        // 寫入內容並通知其他監聽器。
        textarea.value = item.content;
        textarea.dispatchEvent(
          new Event("input", { bubbles: true }),
        );
        textarea.dispatchEvent(
          new Event("change", { bubbles: true }),
        );

        modal.hide();
      });

      cardList.appendChild(card);
    }

    // 切換大類後，手機端回到小類列表的頂部。
    cardList.scrollTop = 0;
  }

  // 大類按鈕：使用 DOM API 建立，不拼接用戶數據。
  options.categories.forEach((category, index) => {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "nav-link template-category";
    button.textContent = category.title;
    button.dataset.categoryIndex = String(index);
    button.setAttribute("aria-pressed", "false");

    button.addEventListener("click", () => {
      renderCategory(index);
    });

    categoryNav.appendChild(button);
  });

  // 綁定入口函數參數指定的所有按鈕。
  for (const buttonId of buttonIds) {
    const button = document.getElementById(buttonId);

    if (!button) {
      console.warn(`找不到模板選擇按鈕：${buttonId}`);
      continue;
    }

    button.addEventListener("click", () => {
      const initialIndex = Math.min(
        activeCategoryIndex,
        options.categories.length - 1,
      );

      if (initialIndex >= 0) {
        renderCategory(initialIndex);
      }

      modal.show();
    });
  }

  // 頁面不再需要時，可以透過此事件清理動態 DOM。
  modalElement.addEventListener("hidden.bs.modal", () => {
    // 此處保留彈窗，方便下一次重用。
  });
}