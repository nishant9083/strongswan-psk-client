/*
 * Copyright (C) 2023 Relution GmbH
 * Copyright (C) 2014-2025 Tobias Brunner
 *
 * Copyright (C) secunet Security Networks AG
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the
 * Free Software Foundation; either version 2 of the License, or (at your
 * option) any later version.  See <http://www.fsf.org/copyleft/gpl.txt>.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * for more details.
 */

package org.strongswan.android.logic;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.strongswan.android.data.DatabaseHelper;
import org.strongswan.android.data.ManagedConfigurationService;
import org.strongswan.android.data.VpnProfile;
import org.strongswan.android.data.VpnProfileSqlDataSource;
import org.strongswan.android.security.LocalCertificateKeyStoreProvider;
import org.strongswan.android.utils.Constants;
import org.strongswan.android.logic.fineteq.FinteQInitializer;
import org.strongswan.android.logic.fineteq.manager.FinteQVpnManager;

import java.security.Security;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.core.os.HandlerCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

public class StrongSwanApplication extends Application
{
	private static final String TAG = StrongSwanApplication.class.getSimpleName();

	private static Context mContext;
	private static StrongSwanApplication mInstance;

	private final ExecutorService mExecutorService = Executors.newFixedThreadPool(4);
	private final Handler mMainHandler = HandlerCompat.createAsync(Looper.getMainLooper());

	private ManagedConfigurationService mManagedConfigurationService;
	private ManagedTrustedCertificateManager mTrustedCertificateManager;
	private ManagedUserCertificateManager mUserCertificateManager;

	private DatabaseHelper mDatabaseHelper;

	private final BroadcastReceiver mRestrictionsReceiver = new BroadcastReceiver()
	{
		@Override
		public void onReceive(Context context, Intent intent)
		{
			Log.d(TAG, "Managed configuration changed");
			reloadManagedConfigurationAndNotifyListeners();
		}
	};

	static
	{
		Security.addProvider(new LocalCertificateKeyStoreProvider());
	}

	@Override
	public void onCreate()
	{
		super.onCreate();

		StrongSwanApplication.mContext = getApplicationContext();
		StrongSwanApplication.mInstance = this;

		mDatabaseHelper = new DatabaseHelper(mContext);

		mManagedConfigurationService = new ManagedConfigurationService(mContext);

		mTrustedCertificateManager = new ManagedTrustedCertificateManager(mContext, mExecutorService, mMainHandler,
																		  mManagedConfigurationService, mDatabaseHelper);

		mUserCertificateManager = new ManagedUserCertificateManager(mContext, mManagedConfigurationService, mDatabaseHelper);

		reloadManagedConfigurationAndNotifyListeners();

		final IntentFilter restrictionsFilter = new IntentFilter(Intent.ACTION_APPLICATION_RESTRICTIONS_CHANGED);
		registerReceiver(mRestrictionsReceiver, restrictionsFilter);

		// Initialize FinteQ VPN on app startup
		Log.d(TAG, "Initializing FinteQ VPN");
		FinteQInitializer.initializeVpnSetup(mContext, new FinteQVpnManager.FinteQVpnManagerCallback() {
			@Override
			public void onVpnProfileCreated(VpnProfile profile) {
				Log.d(TAG, "FinteQ VPN profile created: " + profile.getName());

				try {
					// Save the profile to the database
					VpnProfileSqlDataSource dataSource = new VpnProfileSqlDataSource();
					dataSource.open();
					VpnProfile savedProfile = dataSource.insertProfile(profile);
					dataSource.close();

					if (savedProfile != null) {
						Log.d(TAG, "FinteQ VPN profile saved to database with ID: " + savedProfile.getId());

						// Notify listeners that a new profile has been added
						Intent profilesChanged = new Intent(Constants.VPN_PROFILES_CHANGED);
						profilesChanged.putExtra(Constants.VPN_PROFILES_MULTIPLE, new String[]{String.valueOf(savedProfile.getUUID())});
						LocalBroadcastManager.getInstance(mContext).sendBroadcast(profilesChanged);
					} else {
						Log.e(TAG, "Failed to save FinteQ VPN profile to database");
					}
				} catch (Exception e) {
					Log.e(TAG, "Error saving FinteQ VPN profile: " + e.getMessage());
				}
			}

			@Override
			public void onError(String errorMessage, int errorCode) {
				Log.e(TAG, "FinteQ VPN initialization error: " + errorMessage + " (code: " + errorCode + ")");
			}
		});
	}

	private void reloadManagedConfigurationAndNotifyListeners()
	{
		final Set<String> uuids = new HashSet<>(mManagedConfigurationService.getManagedProfiles().keySet());

		mManagedConfigurationService.loadConfiguration();
		mManagedConfigurationService.updateSettings();

		mUserCertificateManager.update();
		mTrustedCertificateManager.update(() -> {
			uuids.addAll(mManagedConfigurationService.getManagedProfiles().keySet());

			Log.d(TAG, "Send profiles changed broadcast");
			Intent profilesChanged = new Intent(Constants.VPN_PROFILES_CHANGED);
			profilesChanged.putExtra(Constants.VPN_PROFILES_MULTIPLE, uuids.toArray(new String[0]));
			LocalBroadcastManager.getInstance(mContext).sendBroadcast(profilesChanged);
		});
	}

	/**
	 * Returns the current application context
	 *
	 * @return context
	 */
	public static Context getContext()
	{
		return StrongSwanApplication.mContext;
	}

	/**
	 * Returns the current application object
	 *
	 * @return application
	 */
	public static StrongSwanApplication getInstance()
	{
		return StrongSwanApplication.mInstance;
	}

	/**
	 * Returns a thread pool to run tasks in separate threads
	 *
	 * @return thread pool
	 */
	public Executor getExecutor()
	{
		return mExecutorService;
	}

	/**
	 * Returns a handler to execute stuff by the main thread.
	 *
	 * @return handler
	 */
	public Handler getHandler()
	{
		return mMainHandler;
	}

	/**
	 * Returns a service providing access to the app's managed configuration.
	 *
	 * @return managed configuration
	 */
	public ManagedConfigurationService getManagedConfigurationService()
	{
		return mManagedConfigurationService;
	}

	/**
	 * @return the application's database helper used to access its SQLite database
	 */
	public DatabaseHelper getDatabaseHelper()
	{
		return mDatabaseHelper;
	}

	@Override
	public void onTerminate()
	{
		// Cleanup FinteQ VPN on app termination
		FinteQInitializer.shutdown();
		Log.d(TAG, "FinteQ VPN Manager shutdown");
		super.onTerminate();
	}

	/*
	 * The libraries are extracted to /data/data/org.strongswan.android/...
	 * during installation.  On newer releases most are loaded in JNI_OnLoad.
	 */
	static
	{
		System.loadLibrary("androidbridge");
	}
}
