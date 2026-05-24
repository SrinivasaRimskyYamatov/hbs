**HariboteScript 改訂版 V1.0 言語仕様書**

HariboteScriptはHariboteOS向けアプリケーション開発のための高級言語です。  
ソースコードはC言語へトランスパイルされ、最終的にHariboteOSアプリ(.hrb)として実行されます。

### 目的
- Cより簡潔
- HariboteOS APIを100%利用可能
- GUIアプリ対応
- ゲーム開発対応
- インベーダーゲーム級プログラムを記述可能

---

### 1. エントリーポイント

プログラムは `main` 関数から開始されます。

```hs
func main():Void{
    api.putstr0("Hello World!\n");
    api.end();
}
```

**生成されるCコード:**
```c
void HariMain(void)
{
    api_putstr0("Hello World!\n");
    api_end();
}
```

---

### 2. コメント

```hs
// 一行コメント

/*
複数行
コメント
*/
```

---

### 3. 型

| 型名         | C型              | 説明             |
|--------------|------------------|------------------|
| Int          | int              | 32bit整数        |
| Double       | double           | 倍精度浮動小数点 |
| Bool         | int              | true / false     |
| Byte         | unsigned char    | 1バイト整数      |
| String       | char *           | 文字列           |
| Buffer       | char *           | ポインタ         |
| Array&lt;T&gt; | 実装依存         | 動的配列         |
| Void         | void             | 戻り値なし       |

---

### 4. 定数

```hs
const WIDTH:Int=320;
const HEIGHT:Int=200;
```

---

### 5. 変数

**ローカル変数**
```hs
func main():Void{
    let score:Int=0;
    let name:String="Tomoya";
}
```

**グローバル変数**
```hs
global let score:Int=0;
global let high:Int=0;
```

**static変数**
```hs
static let counter:Int=0;
```

---

### 6. 代入

```hs
score=100;
name="Haribote";
```

---

### 7. 配列

**固定長配列**
```hs
let scores:Int[10];
scores[0]=100;
let x:Int=scores[0];
```

**初期化**
```hs
let nums:Int[]={
    10,
    20,
    30
};
```

**多次元配列**
```hs
let map:Int[20][20];
```

---

### 8. 動的配列 (Array<T>)

```hs
let scores:Array<Int> = new Array<Int>(100);

scores[0] = 50;
let value:Int = scores[0];
let len:Int = scores.length;

scores.push(100);
scores.remove(0);
scores.clear();
```

---

### 9. null

```hs
let ptr:Buffer = null;
if(ptr == null){
}
```

---

### 10. 文字列

```hs
let name:String = "Haribote";
let len:Int = name.length;
let msg:String = "Hello " + name;
```

---

### 11. 文字

```hs
let c:Byte = 'A';
```

---

### 12. 演算子

**算術演算**: `+ - * / %`  
**比較演算**: `== != < > <= >=`  
**論理演算**: `&& || !`

---

### 13. if文

```hs
if(score > 100){
    api.beep(4400000);
}

if(score > 100){
} else {
}
```

---

### 14. while文

```hs
while(running){
}
```

---

### 15. for文

```hs
for(
    let i:Int=0;
    i<10;
    i=i+1
){
}
```

---

### 16. foreach文

```hs
foreach(
    let value:Int
    in scores
){
}
```

---

### 17. break / continue

```hs
break;
continue;
```

---

### 19. 関数

```hs
func hello():Void{
    api.putstr0("Hello");
}

func add(a:Int, b:Int):Int{
    return a + b;
}

let result:Int = add(10, 20);
```

**参照渡し**
```hs
func sort(ref arr:Array<Int>):Void{
}
```

---

### 22. extern関数

```hs
extern func strlen(s:String):Int;
```

---

### 23. HariboteOS API

すべてのAPIは `api.` 名前空間で呼び出します。

```hs
api.putstr0("Hello");
api.end();
```

---

### 24. 主な利用可能API

**出力**
- `api.putchar(c)`
- `api.putstr0(str)`
- `api.putstr1(str, len)`

**ウィンドウ**
- `api.openwin(...)`
- `api.closewin(win)`

**描画**
- `api.putstrwin`, `api.boxfilwin`, `api.point`, `api.linewin`, `api.refreshwin`

**メモリ**
- `api.initmalloc()`, `api.malloc(size)`, `api.free(addr, size)`

**その他**
- キーボード: `api.getkey(mode)`
- タイマー、ビープ音、ファイル操作、コマンドラインなど

---

### 25. Hello World

```hs
func main():Void{
    api.putstr0("Hello, HariboteScript!\n");
    api.end();
}
```

---

### 26. 将来の拡張候補 (V2.0)

- `struct`
- `class`

---

### 27. 設計目標

- HariboteOS APIを100%利用可能
- Cより簡潔
- ローカル・グローバル・static変数対応
- 固定長・多次元・動的配列対応
- GUI・ゲーム開発対応
- Java製トランスパイラでCへ変換

---