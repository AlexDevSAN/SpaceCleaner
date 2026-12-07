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

                // Этот кусок кода отвечает за порядок: Box2D отдаёт два тела в любом порядке, поэтому первым ставим то, у которого бит меньше.
                // Тогда каждую пару проверяем один раз (биты: мусор 1, корабль 2, пуля 4, босс 8, бонус 16, Муся 32)
                if (fixA.getFilterData().categoryBits > fixB.getFilterData().categoryBits) {
                    Fixture fix = fixA;
                    fixA = fixB;
                    fixB = fix;
                }

                int cDef = fixA.getFilterData().categoryBits;
                int cDef2 = fixB.getFilterData().categoryBits;
                GameObject objectA = (GameObject) fixA.getUserData();
                GameObject objectB = (GameObject) fixB.getUserData();

                // Этот кусок кода отвечает за попадание пули в мусор (и снаряд босса), в босса или в Мусю: оба объекта получают hit()
                if (cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.BULLET_BIT
                    || cDef == GameSettings.BULLET_BIT && cDef2 == GameSettings.BOSS_BIT
                    || cDef == GameSettings.BULLET_BIT && cDef2 == GameSettings.MUSYA_BIT) {
                    objectA.hit();
                    objectB.hit();
                }

                // Этот кусок кода отвечает за мусор или снаряд, врезавшийся в корабль: у корабля hit() (минус жизнь), у мусора crash(),
                // он разбивается без очков, иначе неуязвимым кораблём можно было бы таранить мусор ради очков
                if (cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.SHIP_BIT) {
                    objectA.crash();
                    objectB.hit();
                }

                // Этот кусок кода отвечает за пойманный бонус: hit() только у бонуса, корабль от бонуса жизнь не теряет
                if (cDef == GameSettings.SHIP_BIT && cDef2 == GameSettings.BONUS_BIT) {
                    objectB.hit();
                }

                // Этот кусок кода отвечает за Мусю, которую поймал корабль: у неё вызываем rescue(), а не hit(), это не попадание
                if (cDef == GameSettings.SHIP_BIT && cDef2 == GameSettings.MUSYA_BIT) {
                    ((MusyaObject) objectB).rescue();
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
