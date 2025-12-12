package g62876.dev3.labyrinthe.model.move;

import g62876.dev3.labyrinthe.model.Player;
import g62876.dev3.labyrinthe.model.Position;
import g62876.dev3.labyrinthe.model.command.Command;

/**
 * Commande de deplacement de joueur avec undo.
 */
public class MovePlayerCommand implements Command {

    private final Player player;
    private final Position from;
    private final Position to;

    public MovePlayerCommand(Player player, Position to) {
        this.player = player;
        this.from = player.getPosition();
        this.to = to;
    }

    @Override
    public void execute() {
        player.setPosition(to);
    }

    @Override
    public void undo() {
        player.setPosition(from);
    }
}
