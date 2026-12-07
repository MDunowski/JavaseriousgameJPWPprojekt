package pokeranalityk.dzwiek;

/**
 * Dźwięk w grze: muzyka w menu (menu.wav), muzyka podczas rozgrywki
 * (ingame.wav) oraz efekty po ocenie decyzji (right.wav / wrong.wav).
 * Wszystkie pliki leżą w folderze "muzyka". Jeden przełącznik wł./wył.
 */
public class MenedzerDzwieku {

    private final KlipDzwiekowy muzykaMenu = new KlipDzwiekowy("menu.wav", -12f);
    private final KlipDzwiekowy muzykaGry = new KlipDzwiekowy("ingame.wav", -16f);
    private final KlipDzwiekowy dzwiekDobrze = new KlipDzwiekowy("right.wav", -4f);
    private final KlipDzwiekowy dzwiekZle = new KlipDzwiekowy("wrong.wav", -4f);

    private boolean wlaczony = true;
    /** Muzyka, która powinna teraz grać (null = cisza). */
    private KlipDzwiekowy biezacy;

    public MenedzerDzwieku() {
        muzykaMenu.wczytajWTle();
        muzykaGry.wczytajWTle();
        dzwiekDobrze.wczytajWTle();
        dzwiekZle.wczytajWTle();
    }

    public void grajMuzykeMenu() {
        zmienMuzyke(muzykaMenu);
    }

    public void grajMuzykeGry() {
        zmienMuzyke(muzykaGry);
    }

    public void zagrajDobrze() {
        if (wlaczony) {
            dzwiekDobrze.zagrajRaz();
        }
    }

    public void zagrajZle() {
        if (wlaczony) {
            dzwiekZle.zagrajRaz();
        }
    }

    public boolean czyWlaczony() {
        return wlaczony;
    }

    public void setWlaczony(boolean wlaczony) {
        this.wlaczony = wlaczony;
        if (biezacy != null) {
            if (wlaczony) {
                biezacy.zapetlaj();
            } else {
                biezacy.zatrzymaj();
            }
        }
    }

    public void zamknij() {
        muzykaMenu.zamknij();
        muzykaGry.zamknij();
        dzwiekDobrze.zamknij();
        dzwiekZle.zamknij();
    }

    private void zmienMuzyke(KlipDzwiekowy dalej) {
        if (biezacy != null && biezacy != dalej) {
            biezacy.zatrzymaj();
        }
        biezacy = dalej;
        if (wlaczony) {
            dalej.zapetlaj();
        }
    }
}
