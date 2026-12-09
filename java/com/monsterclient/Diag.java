package com.monsterclient;

/** Guarda o primeiro erro de cada parte do client, para aparecer em Avançado > Diagnóstico. */
public class Diag {

    public static volatile String tick, hud, model, menu;

    private static String describe(Throwable t) {
        StackTraceElement[] st = t.getStackTrace();
        String where = st.length > 0 ? st[0].getFileName() + ":" + st[0].getLineNumber() : "?";
        return t.getClass().getSimpleName() + " em " + where;
    }

    public static void tick(Throwable t) { if (tick == null) tick = describe(t); }
    public static void hud(Throwable t) { if (hud == null) hud = describe(t); }
    public static void model(Throwable t) { if (model == null) model = describe(t); }
    public static void menu(Throwable t) { if (menu == null) menu = describe(t); }

    public static String summary() {
        StringBuilder sb = new StringBuilder();
        if (tick != null) sb.append("funções: ").append(tick).append("  ");
        if (hud != null) sb.append("HUD: ").append(hud).append("  ");
        if (model != null) sb.append("itens: ").append(model).append("  ");
        if (menu != null) sb.append("menu: ").append(menu).append("  ");
        return sb.length() == 0 ? "tudo certo, nenhum erro registrado." : sb.toString().trim();
    }
}
