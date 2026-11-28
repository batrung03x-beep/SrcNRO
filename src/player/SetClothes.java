package player;


/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


import item.Item;

public class SetClothes {

    private Player player;

    public SetClothes(Player player) {
        this.player = player;
    }

    public byte songoku;
    public byte thienXinHang;
    public byte kirin;
    public byte kaioken;
    public byte thanVuTruKaio;

    public byte ocTieu;
    public byte pikkoroDaimao;
    public byte picolo;
    public byte lienHoan;
    public byte nail;

    public byte kakarot;
    public byte cadic;
    public byte nappa;
    public byte giamSatThuong;
    public byte cadicM;

    public byte worldcup;
    public byte setDHD;

    public boolean godClothes;
    public int ctHaiTac = -1;

    public void setup() {
        setDefault();
        setupSKT();

        this.godClothes = true;
        for (int i = 0; i < 5; i++) {
            Item item = this.player.inventory.itemsBody.get(i);
            if (item.isNotNullItem()) {
                if (item.template.id > 567 || item.template.id < 555) {
                    this.godClothes = false;
                    break;
                }
            } else {
                this.godClothes = false;
                break;
            }
        }

        Item ct = this.player.inventory.itemsBody.get(5);
        if (ct.isNotNullItem()) {
            switch (ct.template.id) {
                case 618: case 619: case 620: case 621:
                case 622: case 623: case 624: case 626: case 627:
                    this.ctHaiTac = ct.template.id;
                    break;
            }
        }
    }

    private void setupSKT() {
        for (int i = 0; i < 5; i++) {
            Item item = this.player.inventory.itemsBody.get(i);

            if (item == null || !item.isNotNullItem()) {
                continue;
            }

            boolean isActSetForItem = false;
            for (Item.ItemOption io : item.itemOptions) {
                if (io == null || io.optionTemplate == null) {
                    continue;
                }

                switch (io.optionTemplate.id) {
                    case 129: case 141: isActSetForItem = true; songoku++; break;
                    case 127: case 139: isActSetForItem = true; thienXinHang++; break;
                    case 128: case 140: isActSetForItem = true; kirin++; break;
                    case 131: case 143: isActSetForItem = true; ocTieu++; break;
                    case 132: case 144: isActSetForItem = true; pikkoroDaimao++; break;
                    case 130: case 142: isActSetForItem = true; picolo++; break;
                    case 135: case 138: isActSetForItem = true; nappa++; break;
                    case 133: case 136: isActSetForItem = true; kakarot++; break;
                    case 134: case 137: isActSetForItem = true; cadic++; break;
                    case 250: case 253: isActSetForItem = true; kaioken++; break;
                    case 251: case 254: isActSetForItem = true; lienHoan++; break;
                    case 252: case 255: isActSetForItem = true; giamSatThuong++; break;
                    case 21:
                        if (io.param == 80) {
                            setDHD++;
                        }
                        break;
                    case 245: case 246: case 247: case 248: isActSetForItem = true; thanVuTruKaio++; break;
                    case 237: case 238: case 239: case 240: isActSetForItem = true; nail++; break;
                    case 241: case 242: case 243: case 244: isActSetForItem = true; cadicM++; break;
                }

                if (isActSetForItem) {
                    break;
                }
            }
        }
    }

    private void setDefault() {
        this.songoku = 0;
        this.thienXinHang = 0;
        this.kirin = 0;
        this.kaioken = 0;
        this.thanVuTruKaio = 0;
        this.ocTieu = 0;
        this.pikkoroDaimao = 0;
        this.picolo = 0;
        this.lienHoan = 0;
        this.nail = 0;
        this.kakarot = 0;
        this.cadic = 0;
        this.nappa = 0;
        this.giamSatThuong = 0;
        this.cadicM = 0;
        this.worldcup = 0;
        this.setDHD = 0;
        this.godClothes = false;
        this.ctHaiTac = -1;
    }

    public boolean checkSetGod() {
        if (this.player.isBot) {
            return false;
        }
        for (int i = 0; i < 5; i++) {
            Item item = this.player.inventory.itemsBody.get(i);
            if (item.isNotNullItem()) {
                if (item.template.id < 555 || item.template.id > 567) {
                    return false;
                }
            } else {
                return false;
            }
        }
        return true;
    }

    public boolean checkSetDes() {
        if (this.player.isBot) {
            return false;
        }
        for (int i = 0; i < 5; i++) {
            Item item = this.player.inventory.itemsBody.get(i);
            if (item.isNotNullItem()) {
                if (item.template.id < 650 || item.template.id > 662) {
                    return false;
                }
            } else {
                return false;
            }
        }
        return true;
    }

    public void dispose() {
        this.player = null;
    }
}