import { createShakaPlayer } from './player.ts';
import { allocateTestMemory, checkUserPwd, f_app_image_encoded, f_app_video_encoded, f_app_video_mime, fixVideoPoster, replaceSpecialDivs } from './player_base.ts';


import { KtTemplateCategory, KtTemplateItem, MyApp, myapp_curr,JsClientInfo,
         myapp_init
     } from "zkts-shared";

void MyApp;
void KtTemplateItem

import { initTemplatePicker, type TemplateCategory, type TemplateItem } from './template-picker.ts'


export { MyApp, myapp_init, myapp_curr, client_page_context } from 'zkts-shared';
export { replaceSpecialDivs } from './player_base.ts'

export { start_tplpicker_demo } from './main_picker.ts'
export { initTemplatePicker } from './template-picker.ts'


const CVersion = "v1.0.2"

/*
这可以称之为 我称之为 对应的伴侣接口。
该接口在 kotlin/js中定义为 external interface JsTemplateStore
然后在ts中重新用ts定义 然后提供实现类。

*/
export interface JsTemplateStoreTs {
    getTemplate(id: string): string | null;
    saveTemplate(id: string, content: string): void;
    hello(): string;
    client_info():JsClientInfo
}


export class MyTemplateStoreTsImpl implements JsTemplateStoreTs {
    client_info(): JsClientInfo {
        // https://example.com:8080/video/index.html?id=123#player
        const pathname = window.location.pathname
        return new JsClientInfo(
            pathname
        )

        /*

        const url = window.location.href;
        console.log(url);

        location.href       // 完整 URL
        location.origin     // http://192.168.8.3:8080
        location.protocol   // http:
        location.host       // 192.168.8.3:8080
        location.hostname   // 192.168.8.3
        location.port       // 8080
        location.pathname   // /takahome/public/index.html
        location.search     // ?a=123
        location.hash       // #xxx

        */

        // return window.location.href
        // throw new Error('Method not implemented.');
    }
    
    getTemplate(_id: string): string | null {
        // TODO: 实现获取模板的逻辑
        return null;
    }

    saveTemplate(_id: string, _content: string): void {
        // TODO: 实现保存模板的逻辑
    }

    hello(): string {
        return `Hello from TypeScript! ${CVersion}`;
    }
}

myapp_init(new MyTemplateStoreTsImpl())
console.log("step41814 myapp_inited")

const myapp = myapp_curr();
const appc = myapp.appc;

void test_120
function test_120(){

    const mts=new MyTemplateStoreTsImpl()

    myapp.demo_set_store(mts)

}


export function setupTemplatePicker() {


    function f_cvt(data: readonly KtTemplateCategory[]): TemplateCategory[] {
        const r = data.map(cat => {

            let items = cat.items.asJsReadonlyArrayView().map(item => {

                const titem: TemplateItem = {
                    id: item.id,// "item-id",
                    title: item.title,
                    content: item.content,
                }
                return titem
            });

            const category: TemplateCategory = {
                id: cat.id,
                title: cat.title,
                items: items,  // 或者简写为 items
            };

            return category;


        });

        return r;


    }

    const tpcats = appc.routes.search_tpl_data.asJsReadonlyArrayView()

    const categories = f_cvt(tpcats)

    initTemplatePicker({
        buttonIds: [appc.routes.app_search_tplbtn_ID],
        textareaId: appc.routes.app_search_textarea_ID,
        categories,
        title: "選擇搜索模板",
    });
}



async function setupStepA(): Promise<void> {
    allocateTestMemory(666);

    stop_other_videos();

    if (url_public_parts()) {
        const ok = await checkUserPwd();
        if (!ok) {
            return;
        }
    }

    //如果密码输入正确 才能解码html文本内容。否则就直接退出 并不继续进行解码。
    replaceSpecialDivs();

    if (false) {
        test_all();
    }

    if (f_app_image_encoded()) {
        fixVideoPoster();
    }
}


export async function setupMedia(): Promise<void> {
    // const myapp = myapp_curr();
    const appCommon = appc// myapp.appCommon();
    void appCommon

    if (!f_app_video_encoded()) {
        return;
    }

    await setupStepA();


    /*

    html中 获取所有video元素
    其中id是 TAKA开头的元素选择出来
    打印其完整的id

    video元素的id的格式是 TAKA-123456-xyzabcbcbcb 
    id将TAKA四个字符去掉就是vid 视频id
    video source src-path="/takahome/api/video/{vid}"




    */
    console.log("step51709");
    /*
    注意 这个匹配要忽略大小写。因为html生成的时候 可能全部转换小写？
    */
    const PRE = "TAK";
    const videos = Array.from(
        document.querySelectorAll<HTMLVideoElement>(
            `video[id^="${PRE}" i]`
        )
    ).filter(video => {
        return appc.check_tag_load_video(video.id);
    });

    console.log(`step90808 ${videos.length}`);
    // const single = videos.length == 1;

    for (const video of videos) {
        await handle_single_video(video);
    }

    console.log("step39481");

}


/*
下面是对video进行自定义数据初始化的过程。
希望进行改造：
1. 循环调用getMpd检测mpdurl是否正常，最多检测N=5次。每次暂停5秒。
2  每次发现文件不存在 利用第三方的js pop message的框架，向用户发送通知。通知延迟5秒自动关闭。

*/

async function handle_single_video(video: HTMLVideoElement) {
    const MAX_RETRY = 19;
    const WAIT_MS = 3000;

    console.log(`step26892 bind video begin ${video.id}`);

    const appCommon = appc;
    const tagid = video.id
    const mpdurl = appCommon.get_video_url_public_byTagId(tagid);
    //location url

    let mpdFound = false;

    for (let i = 1; i <= MAX_RETRY; i++) {
        const result = await getMpd(mpdurl);

        if (result !== "wait") {
            console.log(
                `MPD XML found ${video.id}, attempt=${i}`
            );

            mpdFound = true;
            break;
        }

        const msg = `视频文件正在准备，请稍等（${i}）`;

        console.log(msg);

        showMessage(msg, WAIT_MS + 1000);

        // 最后一次不需要再等待
        if (i < MAX_RETRY) {
            await sleep(WAIT_MS);
        }
    }

    if (!mpdFound) {
        console.log(
            `MPD still not found, skip video ${video.id}`
        );
        return;
    }

    await createShakaPlayer(
        video,
        f_app_video_encoded(),
        mpdurl
    );

    console.log(`step26892 bind video end ${video.id}`);
}


function sleep(ms: number): Promise<void> {
    return new Promise(resolve => setTimeout(resolve, ms));
}



function showMessage(message: string, delay: number): void {
    const div = document.createElement("div");

    div.textContent = message;

    Object.assign(div.style, {
        position: "fixed",
        top: "20px",
        left: "50%",
        transform: "translateX(-50%)",
        padding: "12px 20px",
        background: "#333",
        color: "#fff",
        zIndex: "99999",
        borderRadius: "5px"
    });

    document.body.appendChild(div);

    setTimeout(() => {
        div.remove();
    }, delay);
}

function stop_other_videos() {

    document.addEventListener("play", (e: Event) => {
        if (!(e.target instanceof HTMLVideoElement)) {
            return;
        }

        // 获取页面中所有的 video 元素
        const videos = document.getElementsByTagName("video");

        // 遍历所有视频，暂停除了当前播放之外的其他视频
        for (const video of videos) {
            if (video !== e.target) {
                video.pause();
            }
        }
    }, true);

}

async function getMpd(url: string): Promise<string> {
    const response = await fetch(url);

    if (response.ok) {
        return await response.text();
    }

    if (response.status === 404) {
        return "wait";
    }

    throw new Error(`HTTP ${response.status}`);
}


export function handle_search_query(event: any) {
    const parameters = event.detail.parameters;

    function myTransform(value: string) {
        const appc = myapp_curr().appc
        const qenc = appc.cutils.encode_myspecial(value)
        return qenc
    }

    if (false) {
        console.log("step27898")
        console.log("parameters =", parameters);
        console.log("keys =", Object.keys(parameters));
        console.log("query =", parameters.query);
    }

    if (parameters.has("query")) {
        console.log("step86546 query encode");
        parameters.set(
            "query",
            myTransform(parameters.get("query"))
        );
    }
}


export async function test_all() {
    console.log("step96072 test all")
    // myapp_init()
    f_app_video_encoded()
    test_a()
    test_kt()
    const sa = await appc.test_suspend();
    console.log(`step13133 ${sa}`)

}


function test_a() {
    console.log(
        "mse MediaSource =", window.MediaSource);

    console.log("mse typeof =", typeof window.MediaSource);

    console.log(
        "mse isTypeSupported =",
        window.MediaSource &&
        MediaSource.isTypeSupported(
            f_app_video_mime()
        )
    );
}


function test_kt() {
    /*
    检查kt js lib是否正常加载。
    */

    const myapp = myapp_curr();
    console.log("step29244 state:" + myapp.hello());
    console.log("step22254 stateSJS:" + myapp.hello2());
    console.log("step66560 appSJS:" + myapp.appCommon().hello());

}


/*
这种方法给windows注册函数 目的是方便在tag中直接调用函数

<button type="button" onclick="clearQuery()">清空内容</button>

*/

declare global {
    interface Window {
        clearQuery: () => void;
    }
}

export function clearQuery() {
    const input = document.getElementById("query-input") as HTMLInputElement;
    input.value = "";
}

window.clearQuery = clearQuery;


function url_public_parts() {
    const pathname = window.location.pathname;
    return pathname.startsWith("/takahome/public/")

}


