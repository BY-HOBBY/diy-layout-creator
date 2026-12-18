package org.diylc.swing.actions.file;

import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import javax.swing.AbstractAction;
import org.diylc.swingframework.CheckBoxListDialog;

import org.diylc.common.IPlugInPort;
import org.diylc.common.ITask;
import org.diylc.core.IView;
import org.diylc.lang.LangUtil;
import org.diylc.swing.ActionFactory;
import org.diylc.swing.ISwingUI;
import org.diylc.swing.gui.DialogFactory;
import org.diylc.swing.plugins.file.FileFilterEnum;

public class ExportBlocksAction extends AbstractAction {

  private static final long serialVersionUID = 1L;

  private ISwingUI swingUI;
  private IPlugInPort plugInPort;

  public ExportBlocksAction(ISwingUI swingUI, IPlugInPort plugInPort) {
    super();
    this.swingUI = swingUI;
    this.plugInPort = plugInPort;
    putValue(AbstractAction.NAME, "Export Building Blocks");
    // putValue(AbstractAction.SMALL_ICON, IconLoader.Print.getIcon());
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    ActionFactory.LOG.info("ExportBuildingBlocksAction triggered");

    List<String> blockNames = plugInPort.getBlockNames();
    if (blockNames.isEmpty()) {
      swingUI.showMessage(LangUtil.translate("No building blocks found to export."),
          LangUtil.translate("Error"), IView.ERROR_MESSAGE);
      return;
    }

    String[] options = blockNames.toArray(new String[0]);

    Arrays.sort(options, new Comparator<String>() {

      @Override
      public int compare(String o1, String o2) {
        return o1.compareToIgnoreCase(o2);
      }
    });

    CheckBoxListDialog dialog =
        new CheckBoxListDialog(swingUI.getOwnerFrame(),
            LangUtil.translate("Export Building Blocks"), options);

    dialog.setVisible(true);

    if (!Objects.equals(dialog.getSelectedButtonCaption(), "OK")) {
      return;
    }

    Object[] selected = dialog.getSelectedOptions();

    if (selected.length == 0) {
      swingUI.showMessage(LangUtil.translate("No building blocks selected for export."),
          LangUtil.translate("Error"),
          IView.ERROR_MESSAGE);
      return;
    }

    final List<String> selectedBlocks = new ArrayList<String>();
    for (Object key : selected) {
      selectedBlocks.add(key.toString());
    }

    final String owner = System.getProperty("user.name");

    File initialFile = new File(owner == null ? "building blocks.xml"
        : ("building blocks by " + owner.toLowerCase() + ".xml"));

    final File file = DialogFactory.getInstance().showSaveDialog(swingUI.getOwnerFrame(),
        FileFilterEnum.XML.getFilter(), initialFile, FileFilterEnum.XML.getExtensions()[0], null);

    if (file != null) {
      swingUI.executeBackgroundTask(new ITask<Void>() {

        @Override
        public Void doInBackground() throws Exception {
          ActionFactory.LOG.debug("Exporting building blocks to " + file.getAbsolutePath());
          plugInPort.exportBlocks(selectedBlocks, owner, file.getAbsolutePath());
          return null;
        }

        @Override
        public void complete(Void result) {
          swingUI.showMessage(
              String.format(LangUtil.translate("Building blocks exported to \"%s\"."),
                  file.getName()),
              LangUtil.translate("Success"), ISwingUI.INFORMATION_MESSAGE);
        }

        @Override
        public void failed(Exception e) {
          ActionFactory.LOG.error("Could not export building blocks", e);
          swingUI.showMessage(
              String.format(LangUtil.translate("Could not export building blocks: %s"),
                  e.getMessage()),
              LangUtil.translate("Error"),
              ISwingUI.ERROR_MESSAGE);
        }
      }, true);
    }
  }
}
