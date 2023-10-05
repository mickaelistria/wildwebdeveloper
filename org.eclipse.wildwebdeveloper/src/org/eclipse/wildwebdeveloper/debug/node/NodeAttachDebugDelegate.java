/*******************************************************************************
 * Copyright (c) 2019 Red Hat Inc. and others.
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
package org.eclipse.wildwebdeveloper.debug.node;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.variables.VariablesPlugin;
import org.eclipse.debug.core.ILaunchConfiguration;
import org.eclipse.wildwebdeveloper.Activator;
import org.eclipse.wildwebdeveloper.debug.LaunchConstants;
import org.eclipse.wildwebdeveloper.embedder.node.NodeJSManager;

public class NodeAttachDebugDelegate extends VSCodeJSDebugDelegate {

	static final String ID = "org.eclipse.wildwebdeveloper.launchConfiguration.nodeDebugAttach"; //$NON-NLS-1$

	// see https://github.com/Microsoft/vscode-node-debug/blob/master/src/node/nodeDebug.ts LaunchRequestArguments
	static final String ADDRESS = "address"; //$NON-NLS-1$
	static final String LOCAL_ROOT = "localRoot"; //$NON-NLS-1$
	static final String REMOTE_ROOT = "remoteRoot"; //$NON-NLS-1$

	public NodeAttachDebugDelegate() {
		super("pwa-node", NodeJSManager.getNodeJsLocation());
	}

	@Override
	protected Map<String, Object> customParams(ILaunchConfiguration configuration) {
		Map<String, Object> res = new HashMap<>();
		try {
			res.put(ADDRESS, configuration.getAttribute(ADDRESS, "no address defined")); //$NON-NLS-1$
			res.put(LaunchConstants.PORT, configuration.getAttribute(LaunchConstants.PORT, -1));
			res.put("continueOnAttach", true);
			if (configuration.hasAttribute(LOCAL_ROOT)) {
				res.put(LOCAL_ROOT, VariablesPlugin.getDefault().getStringVariableManager().performStringSubstitution(configuration.getAttribute(LOCAL_ROOT, "")));
			}
			if (configuration.hasAttribute(REMOTE_ROOT)) {
				res.put(REMOTE_ROOT, configuration.getAttribute(REMOTE_ROOT, ""));
			}
		} catch (CoreException ex) {
			Activator.getDefault().getLog().log(ex.getStatus());
		}
		return res;
	}

}
