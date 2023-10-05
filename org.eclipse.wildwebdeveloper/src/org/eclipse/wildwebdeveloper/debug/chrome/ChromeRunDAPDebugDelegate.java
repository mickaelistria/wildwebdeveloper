/*******************************************************************************
 * Copyright (c) 2020, 2021 Red Hat Inc. and others.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *   Mickael Istria (Red Hat Inc.) - initial implementation
 *   Pierre-Yves B. - Issue #180 Wrong path to nodeDebug.js
 *******************************************************************************/
package org.eclipse.wildwebdeveloper.debug.chrome;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.FileLocator;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.variables.VariablesPlugin;
import org.eclipse.debug.core.ILaunchConfiguration;
import org.eclipse.jface.dialogs.ErrorDialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.internal.browser.BrowserManager;
import org.eclipse.ui.internal.browser.IBrowserDescriptor;
import org.eclipse.wildwebdeveloper.Activator;
import org.eclipse.wildwebdeveloper.debug.AbstractHTMLDebugDelegate;
import org.eclipse.wildwebdeveloper.debug.LaunchConstants;
import org.eclipse.wildwebdeveloper.debug.node.VSCodeJSDebugDelegate;

public class ChromeRunDAPDebugDelegate extends VSCodeJSDebugDelegate {
	
	static final String ID = "org.eclipse.wildwebdeveloper.launchConfiguration.chromeRunDebug"; //$NON-NLS-1$

	static final String VERBOSE = "verbose";
	private static final String TRACE = "trace";
	public static final String URL = "url";
	private static final String SOURCE_MAPS = "sourceMaps";
	public static final String REQUEST = "request";
	public static final String LAUNCH = "launch";

	public ChromeRunDAPDebugDelegate() {
		super("pwa-chrome", null);
	}

	@Override
	public Map<String, Object> customParams(ILaunchConfiguration configuration) {
		// user settings
		Map<String, Object> param = new HashMap<>();
		try {
			// Chrome executable arguments
			String argsString = configuration.getAttribute(AbstractHTMLDebugDelegate.ARGUMENTS, "").trim(); //$NON-NLS-1$
			if (!argsString.isEmpty()) {
				Object[] args = Arrays.asList(argsString.split(" ")).stream() //$NON-NLS-1$
						.filter(s -> !s.trim().isEmpty()) //
						.map(s -> {
							try {
								return VariablesPlugin.getDefault().getStringVariableManager().performStringSubstitution(s);
							} catch (CoreException e) {
								IStatus errorStatus = new Status(IStatus.ERROR, Activator.PLUGIN_ID, e.getMessage(), e);
								Activator.getDefault().getLog().log(errorStatus);
								return s;
							}
						}) //
						.toArray();
				if (args.length > 0) {
					param.put(AbstractHTMLDebugDelegate.ARGUMENTS, args);
				}
			}
	
			// File or URL to debug 
			String url = configuration.getAttribute(URL, "");
			if (!url.equals("")) {
				param.put(URL, url);
			} else {
				param.put("file", VariablesPlugin.getDefault().getStringVariableManager().performStringSubstitution(configuration.getAttribute(LaunchConstants.PROGRAM, "no program path defined"))); //$NON-NLS-1$
			}
			param.put(SOURCE_MAPS, true);
			param.put(REQUEST, LAUNCH);
			
			if (configuration.getAttribute(VERBOSE, false)) {
				param.put(TRACE, VERBOSE);
			}
			String  loc = findChromeLocation(configuration);
			if (loc != null) {
				param.put(RUNTIME_EXECUTABLE, loc);
			}
		} catch (CoreException ex) {
			Activator.getDefault().getLog().log(ex.getStatus());
		}
		return param;
	}

	static File findDebugAdapter() {
		URL fileURL;
		try {
			fileURL = FileLocator.toFileURL(
					ChromeRunDAPDebugDelegate.class.getResource("/node_modules/debugger-for-chrome/out/src/chromeDebug.js"));
			return new File(fileURL.toURI());
		} catch (IOException | URISyntaxException e) {
			IStatus errorStatus = new Status(IStatus.ERROR, Activator.PLUGIN_ID, e.getMessage(), e);
			Activator.getDefault().getLog().log(errorStatus);
			Display.getDefault().asyncExec(() -> ErrorDialog.openError(Display.getDefault().getActiveShell(), "Debug error", e.getMessage(), errorStatus)); //$NON-NLS-1$
		}
		return null;
	}

	static String findChromeLocation(ILaunchConfiguration configuration) {
		String res = ""; //$NON-NLS-1$
		try {
			res = configuration.getAttribute(RUNTIME_EXECUTABLE, res);
		} catch (CoreException e) {
			IStatus errorStatus = new Status(IStatus.ERROR, Activator.PLUGIN_ID, e.getMessage(), e);
			Activator.getDefault().getLog().log(errorStatus);
		}
		File executable = new File(res);
		if (executable.isAbsolute() && executable.canExecute()) {
			return res;
		}
		return BrowserManager.getInstance().getWebBrowsers().stream().filter(ChromeExecutableTab::isChrome).findAny().map(IBrowserDescriptor::getLocation).orElse(null);
	}
}
