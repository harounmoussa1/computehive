import { JobParams } from '../../model/job.model';

/**
 * Pour un job CUSTOM, les hyperparamètres viennent uniquement du JSON de configuration.
 * Le serveur exige quand même `params` : on les déduit de ce JSON.
 */
export function readCustomParams(text: string): { params: JobParams } | { error: string } {
  let config: Record<string, unknown>;
  try {
    config = JSON.parse(text);
  } catch {
    return { error: 'La configuration n’est pas un JSON valide.' };
  }
  const epochs = config?.['epochs'];
  if (typeof epochs !== 'number' || !Number.isInteger(epochs) || epochs < 1) {
    return { error: 'La configuration doit contenir "epochs" : un entier supérieur à 0.' };
  }
  // learningRate et batchSize sont ignorés par l’agent ; les valeurs de repli satisfont le serveur.
  const rate = config['learning_rate'];
  const batch = config['batch_size'];
  return {
    params: {
      epochs,
      learningRate: typeof rate === 'number' && rate > 0 ? rate : 0.001,
      batchSize: typeof batch === 'number' && Number.isInteger(batch) && batch > 0 ? batch : 64,
    },
  };
}
