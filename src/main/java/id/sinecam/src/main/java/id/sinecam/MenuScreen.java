package id.sinecam;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    // Foto sekarang resource biasa: assets/sinecam/textures/gui/foto.png
    private static final Identifier FOTO = Identifier.fromNamespaceAndPath("sinecam", "textures/gui/foto.png");

    private final Screen parent;
    private int row;

    public MenuScreen(Screen parent) {
        super(Component.literal("SineCam"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = Config.I;
        row = 0;

        // Foto 64x64 di atas tombol
        ImageWidget foto = ImageWidget.texture(64, 64, FOTO, 64, 64);
        foto.setPosition(width / 2 - 32, height / 2 - 114);
        addRenderableWidget(foto);

        tombol("Mod", () -> c.aktif, () -> c.aktif = !c.aktif);
        tombol("Goyang tangan", () -> c.goyangTangan > 0f, () -> c.goyangTangan = c.goyangTangan > 0f ? 0f : 1f);
        tombol("Miring", () -> c.miring > 0f, () -> c.miring = c.miring > 0f ? 0f : 1f);
        tombol("Menoleh", () -> c.menoleh > 0f, () -> c.menoleh = c.menoleh > 0f ? 0f : 1f);
        tombol("Naik turun", () -> c.naikTurun > 0f, () -> {
            c.naikTurun = c.naikTurun > 0f ? 0f : 1f;
            c.goyangJalan = c.naikTurun;
        });
        tombol("Getaran", () -> c.getaran > 0f, () -> c.getaran = c.getaran > 0f ? 0f : 1f);

        addRenderableWidget(Button.builder(Component.literal("Selesai"), b -> onClose())
                .bounds(width / 2 - 75, height / 2 + 45, 150, 20).build());

        StringWidget oleh = new StringWidget(width / 2 - 100, height / 2 + 68, 200, 9,
                Component.literal("Oleh Rian"), font).alignCenter();
        oleh.setColor(0xFFFFFFFF);
        addRenderableWidget(oleh);

        StringWidget tiktok = new StringWidget(width / 2 - 100, height / 2 + 80, 200, 9,
                Component.literal("Mampir TikTok @Rian.00building1"), font).alignCenter();
        tiktok.setColor(0xFF55FFFF);
        addRenderableWidget(tiktok);
    }

    private void tombol(String nama, BooleanSupplier nyala, Runnable aksi) {
        int x = width / 2 - 154 + (row % 2) * 158;
        int y = height / 2 - 45 + (row / 2) * 24;
        row++;
        addRenderableWidget(Button.builder(label(nama, nyala), b -> {
            aksi.run();
            Config.I.simpan();
            b.setMessage(label(nama, nyala));
        }).bounds(x, y, 150, 20).build());
    }

    private static Component label(String nama, BooleanSupplier nyala) {
        return Component.literal(nama + ": " + (nyala.getAsBoolean() ? "ON" : "OFF"));
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
