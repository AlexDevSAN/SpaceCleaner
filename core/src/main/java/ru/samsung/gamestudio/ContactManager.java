package ru.samsung.gamestudio;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.objects.GameObject;
import ru.samsung.gamestudio.objects.MusyaObject;

public class ContactManager {

    // Этот кусок кода отвечает за ссылку на физический мир
    World world;

    // Этот кусок кода отвечает за установку слушателя столкновений и обработку попаданий
    public ContactManager(World world) {
        this.world = world;

        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {

                Fixture fixA = contact.getFixtureA();
                Fixture fixB = contact.getFixtureB();

                int cDef = fixA.getFilterData().categoryBits;
                int cDef2 = fixB.getFilterData().categoryBits;

                if (cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.BULLET_BIT
                    || cDef2 == GameSettings.TRASH_BIT && cDef == GameSettings.BULLET_BIT
                    || cDef == GameSettings.BOSS_BIT && cDef2 == GameSettings.BULLET_BIT
                    || cDef2 == GameSettings.BOSS_BIT && cDef == GameSettings.BULLET_BIT
                    || cDef == GameSettings.MUSYA_BIT && cDef2 == GameSettings.BULLET_BIT
                    || cDef2 == GameSettings.MUSYA_BIT && cDef == GameSettings.BULLET_BIT) {

                    ((GameObject) fixA.getUserData()).hit();
                    ((GameObject) fixB.getUserData()).hit();
                }

                // Этот кусок кода отвечает за мусор или снаряд, врезавшийся в корабль: у корабля hit() (минус жизнь), у мусора crash() -
                // он разбивается без очков, иначе неуязвимым кораблём можно было бы таранить мусор ради очков
                if (cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.SHIP_BIT) {
                    ((GameObject) fixA.getUserData()).crash();
                    ((GameObject) fixB.getUserData()).hit();
                }
                if (cDef2 == GameSettings.TRASH_BIT && cDef == GameSettings.SHIP_BIT) {
                    ((GameObject) fixB.getUserData()).crash();
                    ((GameObject) fixA.getUserData()).hit();
                }

                // Этот кусок кода отвечает за пойманный бонус: hit() только у бонуса, корабль от бонуса жизнь не теряет
                if (cDef == GameSettings.BONUS_BIT && cDef2 == GameSettings.SHIP_BIT) {
                    ((GameObject) fixA.getUserData()).hit();
                }
                if (cDef2 == GameSettings.BONUS_BIT && cDef == GameSettings.SHIP_BIT) {
                    ((GameObject) fixB.getUserData()).hit();
                }

                // Этот кусок кода отвечает за Мусю, которую поймал корабль: у неё вызываем rescue(), а не hit(), это не попадание
                if (cDef == GameSettings.MUSYA_BIT && cDef2 == GameSettings.SHIP_BIT) {
                    ((MusyaObject) fixA.getUserData()).rescue();
                }
                if (cDef2 == GameSettings.MUSYA_BIT && cDef == GameSettings.SHIP_BIT) {
                    ((MusyaObject) fixB.getUserData()).rescue();
                }
            }

            @Override
            public void endContact(Contact contact) {
            }

            @Override
            public void preSolve(Contact contact, Manifold oldManifold) {
            }

            @Override
            public void postSolve(Contact contact, ContactImpulse impulse) {
            }
        });
    }
}
