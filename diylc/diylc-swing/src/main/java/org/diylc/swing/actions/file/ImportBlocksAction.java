package org.diylc.swing.actions.file;

import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;

import org.diylc.common.IPlugInPort;
import org.diylc.common.ITask;
import org.diylc.core.IView;
import org.diylc.lang.LangUtil;
import org.diylc.swing.ActionFactory;
import org.diylc.swing.ISwingUI;
import org.diylc.swing.gui.DialogFactory;
import org.diylc.swing.plugins.file.FileFilterEnum;

public class ImportBlocksAction extends AbstractAction {

  private static final long serialVersionUID = 1L;

  private static final String DIY_EXTENSION = ".diy";

  private ISwingUI swingUI;
  private IPlugInPort plugInPort;

  public ImportBlocksAction(ISwingUI swingUI, IPlugInPort plugInPort) {
    super();
    this.swingUI = swingUI;
    this.plugInPort = plugInPort;
    putValue(AbstractAction.NAME, "Import Building Blocks");
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    ActionFactory.LOG.info("ImportBlocksAction triggered");

    File[] files = DialogFactory.getInstance().showOpenMultiDialog(
        FileFilterEnum.BLOCKS.getFilter(), null, FileFilterEnum.BLOCKS.getExtensions()[0], null,
        swingUI.getOwnerFrame());
    if (files == null || files.length == 0) {
      return;
    }

    // a project file replaces the block of the same name, so ask first; a package adds its
    // blocks under the owner's name and is imported as before
    final List<File> toImport = new ArrayList<File>();
    for (File file : files) {
      String fileName = file.getName();
      if (fileName.toLowerCase().endsWith(DIY_EXTENSION)) {
        String blockName = fileName.substring(0, fileName.length() - DIY_EXTENSION.length());
        if (blockExists(blockName)) {
          int answer = swingUI.showConfirmDialog(
              String.format(
                  LangUtil.translate("A building block named \"%s\" already exists. Overwrite it?"),
                  blockName),
              LangUtil.translate("Import Building Blocks"), IView.YES_NO_CANCEL_OPTION,
              IView.WARNING_MESSAGE);
          if (answer == IView.NO_OPTION) {
            continue;
          }
          if (answer != IView.YES_OPTION) {
            return;
          }
        }
      }
      toImport.add(file);
    }
    if (toImport.isEmpty()) {
      return;
    }

    swingUI.executeBackgroundTask(new ITask<Integer>() {

      @Override
      public Integer doInBackground() throws Exception {
        int count = 0;
        for (File file : toImport) {
          count += plugInPort.importBlocks(file.getAbsolutePath());
        }
        return count;
      }

      @Override
      public void complete(Integer result) {
        String message = toImport.size() == 1
            ? String.format(LangUtil.translate("%s building block(s) imported from \"%s\"."),
                result, toImport.get(0).getName())
            : String.format(LangUtil.translate("%s building block(s) imported."), result);
        swingUI.showMessage(message, LangUtil.translate("Success"),
            ISwingUI.INFORMATION_MESSAGE);
      }

      @Override
      public void failed(Exception e) {
        swingUI.showMessage(
            String.format(LangUtil.translate("Could not import building blocks: %s"),
                e.getMessage()),
            LangUtil.translate("Error"),
            ISwingUI.ERROR_MESSAGE);
      }
    }, true);
  }

  // block names are file names, which macOS and Windows compare without case
  private boolean blockExists(String blockName) {
    for (String name : plugInPort.getBlockNames()) {
      if (name.equalsIgnoreCase(blockName)) {
        return true;
      }
    }
    return false;
  }
}
