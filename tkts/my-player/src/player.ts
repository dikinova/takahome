
import shaka from 'shaka-player';

import { myapp_curr } from "zkts-shared";
void myapp_curr;
import { getBitDecodeTable } from './player_base';


/**
 * 预计算 0~255 的 bit reversal。
 *
 * 例如：
 *
 * 00000001 -> 10000000
 * 10110010 -> 01001101
 */
const BIT_REVERSE = new Uint8Array(256);

for (let i = 0; i < 256; i++) {
    let x = i;

    x = ((x & 0xf0) >> 4) | ((x & 0x0f) << 4);
    x = ((x & 0xcc) >> 2) | ((x & 0x33) << 2);
    x = ((x & 0xaa) >> 1) | ((x & 0x55) << 1);

    BIT_REVERSE[i] = x;
}




/**
 * 下面是对数组按照字节进行处理。
 * 采用的查表法。
 * 如果计算本身很简单，比如就是字节内的位异或之类，是否不用查表的速度会更快？
 * 
 * 对 ArrayBuffer 原地进行 bit reversal。
 */


let _DecodeTable: Uint8Array | null = null;
function arrayBitsReverse(buffer: ArrayBuffer): void {
    if (_DecodeTable == null) {
        _DecodeTable = getBitDecodeTable();
    }
    const bytes = new Uint8Array(buffer);
    for (let i = 0; i < bytes.length; i++) {
        bytes[i] = _DecodeTable[bytes[i]];
    }


    /*
                        x = myapp.video_decode_byte(x);
    */
}


/**
 * 创建 Shaka Player。
 * 如何通过参数 控制shaka player加载m4s文件的 超时参数和重试次数？
 */
export async function createShakaPlayer(
    video: HTMLVideoElement,
    video_encoded: boolean,
    url: string
): Promise<shaka.Player> {

    // Shaka 初始化
    shaka.polyfill.installAll();

    if (!shaka.Player.isBrowserSupported()) {
        throw new Error('Browser is not supported by Shaka Player');
    }

    const player = new shaka.Player(video);

    /*
     * ------------------------------------------------------------
     * Buffer 配置
     * ------------------------------------------------------------
     */

    player.configure({
        streaming: {
            // 用户暂停后，不再继续下载新的 segment
            stopFetchingOnPause: true,

            // 希望保持大约 30 秒的前向 buffer
            bufferingGoal: 30,

            // 播放开始 / rebuffer 时至少准备 5 秒
            rebufferingGoal: 10,

            // 播放位置后面最多保留 30 秒
            bufferBehind: 60 * 5,

            //streaming.retryParameters：控制 .m4s 等媒体分片请求。

            retryParameters: {
                timeout: 15000,          // 单次请求超时： 15 秒
                stallTimeout: 9000,      // 请求停滞超时： 9 秒
                connectionTimeout: 10000,// 建立连接超时：10 秒
                maxAttempts: 15,          // 最多请求 15 次，包含首次请求
                baseDelay: 2000,         // 首次重试基础间隔： 2 秒
                backoffFactor: 1.3,        // 每次重试间隔乘以 1.3
                fuzzFactor: 0.2           // 重试间隔随机浮动 ±20%
            }
        }
    });


    /*
     * ------------------------------------------------------------
     * HTTP response filter
     * ------------------------------------------------------------
     *
     * Shaka 收到服务器数据以后，
     * 在交给 MP4 parser / MSE 之前，
     * 把每个 byte 的 bit 顺序反转回来。
     */

    const networkingEngine = player.getNetworkingEngine();

    if (!networkingEngine) {
        throw new Error('NetworkingEngine is unavailable');
    }

    networkingEngine.registerResponseFilter(
        (type, response) => {

            /*
             * 只处理媒体 segment。
             *
             * 不要对 manifest 等其他响应进行 bit reversal。
             */
            if (type !== shaka.net.NetworkingEngine.RequestType.SEGMENT) {
                return;
            }

            if (!response.data) {
                return;
            }

            if (response.data instanceof ArrayBuffer) {
                if (video_encoded) {
                    arrayBitsReverse(response.data);
                }
            } else {
                return;
            }


        }
    );


    /*
     * ------------------------------------------------------------
     * Error handling
     * ------------------------------------------------------------
     */

    player.addEventListener('error', (event) => {
        console.error('Shaka error:', event);
    });


    /*
     * ------------------------------------------------------------
     * Load
     * ------------------------------------------------------------
     */

    // await player.load(url);

    await player.load(url)
        .then(() => {
            console.log("Shaka playback loaded");
        })
        .catch(error => {
            console.log(`err81550 player ${url}`)
            console.error(error);
        });

    // console.log('Shaka playback loaded');

    return player;
}








/**
 * 页面初始化
 */
export async function playerMainDemo() {


    const urlstatic = "http://192.168.8.3:8080/takahome/static";

    const video = document.getElementById(
        'demo5-b-mpd'
    ) as HTMLVideoElement | null;

    if (!video) {
        throw new Error('#demo5 not found');
    }

    const mpd_url = urlstatic + '/demo5_b/demo5.mpd';

    try {

        const player = await createShakaPlayer(video, false, mpd_url);

        console.log('Player:', player);

    } catch (error) {
        console.error('Failed to load video:', error);
    }


    if (true) {

        const video = document.getElementById(
            'demo5-c-mpd'
        ) as HTMLVideoElement | null;

        if (!video) {
            throw new Error('#demo5 not found');
        }

        const url = urlstatic + '/demo5_c/demo5.mpd';

        try {

            const player = await createShakaPlayer(video, true, url);

            console.log('Player:', player);

        } catch (error) {
            console.error('Failed to load video:', error);
        }

    }





}


// main();

