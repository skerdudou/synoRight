package sk.synoAdmin.gui;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.table.AbstractTableModel;

import sk.synoAdmin.engine.FolderRights;
import sk.synoAdmin.engine.Group;
import sk.synoAdmin.i18n.Messages;

/**
 * Modèle du tableau des droits d'un dossier : case « Autorisé » éditable, état Photos et fichier en lecture seule.
 * La case part de l'état du fichier marqueur : valider sans rien toucher remet Photos d'équerre sur les fichiers.
 */
final class FolderRightsTableModel extends AbstractTableModel implements RightsTableModel {

	private static final int COLUMN_COUNT = 4;

	private final String folder;
	private final List<FolderRights.GroupRight> rights;
	private final boolean[] wanted;

	/**
	 * @param folder chemin du dossier tel que reçu
	 */
	FolderRightsTableModel(final String folder, final FolderRights folderRights) {
		this.folder = folder;
		this.rights = folderRights.rights();
		this.wanted = new boolean[rights.size()];
		for (int i = 0; i < wanted.length; i++) {
			wanted[i] = rights.get(i).inFile();
		}
	}

	@Override
	public int getRowCount() {
		return rights.size();
	}

	@Override
	public int getColumnCount() {
		return COLUMN_COUNT;
	}

	@Override
	public String getColumnName(final int column) {
		return switch (column) {
			case 0 -> Messages.get("gui.column.allowed");
			case 1 -> Messages.get("gui.column.group");
			case 2 -> "Synology Photos";
			default -> Messages.get("gui.column.file");
		};
	}

	@Override
	public Class<?> getColumnClass(final int column) {
		return column == 0 ? Boolean.class : String.class;
	}

	@Override
	public boolean isCellEditable(final int row, final int column) {
		return column == 0;
	}

	@Override
	public Object getValueAt(final int row, final int column) {
		final FolderRights.GroupRight right = rights.get(row);
		return switch (column) {
			case 0 -> wanted[row];
			case 1 -> right.group().getName();
			case 2 -> yesNo(right.inPhotos());
			default -> yesNo(right.inFile());
		};
	}

	static String yesNo(final boolean value) {
		return Messages.get(value ? "cli.report.yes" : "cli.report.no");
	}

	@Override
	public void setValueAt(final Object value, final int row, final int column) {
		if (column == 0) {
			wanted[row] = Boolean.TRUE.equals(value);
			fireTableRowsUpdated(row, row);
		}
	}

	/** Groupes cochés. */
	Set<Group> wantedGroups() {
		final Set<Group> groups = new LinkedHashSet<>();
		for (int i = 0; i < wanted.length; i++) {
			if (wanted[i]) {
				groups.add(rights.get(i).group());
			}
		}
		return groups;
	}

	/** Une case diffère de l'état initial (fichier marqueur). */
	boolean isModified() {
		for (int i = 0; i < wanted.length; i++) {
			if (wanted[i] != rights.get(i).inFile()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public Map<String, Set<Group>> wanted() {
		return Map.of(folder, wantedGroups());
	}

	@Override
	public boolean hasGap(final int row, final int column) {
		return hasGap(row);
	}

	@Override
	public String toolTip(final int row, final int column) {
		return null;
	}

	@Override
	public boolean hasPendingChanges() {
		for (int i = 0; i < wanted.length; i++) {
			final FolderRights.GroupRight right = rights.get(i);
			if (wanted[i] != right.inPhotos() || wanted[i] != right.inFile()) {
				return true;
			}
		}
		return false;
	}

	/** Écart entre Synology Photos et le fichier pour cette ligne. */
	boolean hasGap(final int row) {
		return rights.get(row).hasGap();
	}
}
